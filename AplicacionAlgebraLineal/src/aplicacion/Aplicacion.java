package aplicacion;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

import archivos.ArchivoMatriz;
import configuracion.Configuracion;

import especiales.MatrizDiagonal;
import especiales.MatrizSimetrica;

import excepciones.DimensionesIncompatiblesExcepcion;
import excepciones.MatrizSingularException;

import nucleo.Matriz;
import nucleo.Vector;
import nucleo.Paso;

import sistema.SistemaLineal;
import sistema.Solucion;
import sistema.TipoSolucion;

public class Aplicacion {
    private final Entrada entrada = new Entrada();
    private final Configuracion config = Configuracion.obtenerInstancia();

    public void iniciar() {
        try (Entrada e = entrada) {
            int opcion;
            do {
                System.out.println("\nLINEAR ALGEBRA");
                System.out.println("1. Matrices");
                System.out.println("2. Vectores");
                System.out.println("3. Matrices especiales");
                System.out.println("4. Sistemas lineales");
                System.out.println("5. Archivos CSV");
                System.out.println("6. Configuración");
                System.out.println("7. Pruebas automáticas");
                System.out.println("0. Salir");

                opcion = entrada.entero("Opción: ", 0, 7);

                try {
                    switch (opcion) {
                        case 1:
                            matrices();
                            break;
                        case 2:
                            vectores();
                            break;
                        case 3:
                            especiales();
                            break;
                        case 4:
                            sistema();
                            break;
                        case 5:
                            archivos();
                            break;
                        case 6:
                            configuracion();
                            break;
                        case 7:
                            break;
                    }

                }catch(DimensionesIncompatiblesExcepcion | MatrizSingularException | IllegalArgumentException | IndexOutOfBoundsException | IOException ex) {
                    System.out.println("No se pudo completar la operación: " + ex.getMessage());
                }

            }while (opcion != 0);
        }catch(Entrada.FinEntrada ex){
            System.out.println("\nEntrada finalizada");
        }
        System.out.println("Fin de la aplicación");
    }

    private void matrices() {
        System.out.println("\nOPERACIONES CON MATRICES");
        System.out.println("1. Sumar");
        System.out.println("2. Restar");
        System.out.println("3. Multiplicar matrices");
        System.out.println("4. Multiplicar por escalar");
        System.out.println("5. Multiplicar por vector");
        System.out.println("6. Transponer");
        System.out.println("7. Traza");
        System.out.println("8. Identidad");
        System.out.println("9. Determinante");
        System.out.println("10. Inversa");
        System.out.println("11. Gauss-Jordan");
        System.out.println("12. Consultar/modificar elemento");
        System.out.println("0. Regresar");

        int op = entrada.entero("Operación: ", 0, 12);
        if (op == 0) {
            return;
        }

        //La identidad no requiere solicitar una matriz
        if (op == 8) {
            mostrar(Matriz.identidad(entrada.entero("Orden: ", 1, 50)));
            return;
        }

        //Las demás operaciones requieren una matriz A
        Matriz a = entrada.matriz("A");
        switch (op) {
            case 1:
                mostrar(a.sumar(entrada.matriz("B")));
                break;
            case 2:
                mostrar(a.restar(entrada.matriz("B")));
                break;
            case 3:
                mostrar(a.multiplicar(entrada.matriz("B")));
                break;
            case 4:
                mostrar(a.multiplicar(entrada.real("Escalar: ")));
                break;
            case 5:
                mostrar(a.multiplicar(entrada.vector("v")));
                break;
            case 6:
                mostrar(a.transponer());
                break;
            case 7:
                mostrar(a.traza());
                break;
            case 9:
                mostrar(a.determinante());
                break;
            case 10:
                mostrar(a.inversa());
                pasos(a.getPasos());
                break;
            case 11:
                mostrar(a.escalonadaReducida());
                pasos(a.getPasos());
                break;
            case 12:
                editar(a);
                break;
        }
    }
    
    private void vectores() {
        System.out.println("\nOPERACIONES CON VECTORES");
        System.out.println("1. Sumar");
        System.out.println("2. Restar");
        System.out.println("3. Multiplicar por escalar");
        System.out.println("4. Producto punto");
        System.out.println("5. Consultar/modificar componente");
        System.out.println("0. Regresar");

        int op = entrada.entero("Operación: ", 0, 5);

        if (op == 0) {
            return;
        }

        Vector v = entrada.vector("v");
        switch (op) {
            case 1:
                mostrar(v.sumar(entrada.vector("w")));
                break;
            case 2:
                mostrar(v.restar(entrada.vector("w")));
                break;
            case 3:
                mostrar(v.escalar(entrada.real("Escalar: ")));
                break;
            case 4:
                mostrar(v.productoPunto(entrada.vector("w")));
                break;
            case 5:
                int i = entrada.entero("Componente: ", 1, v.tam()) - 1;
                mostrar(v.get(i));
                v.set(i, entrada.real("Nuevo valor: "));
                mostrar(v);

                break;
        }
    }
    
    private void especiales() {
        System.out.println("\nMATRICES ESPECIALES");
        System.out.println("1. Matriz diagonal");
        System.out.println("2. Matriz simétrica");
        System.out.println("0. Regresar");

        int tipo = entrada.entero("Tipo: ", 0, 2);

        if (tipo == 0) {
            return;
        }

        int n = entrada.entero("Orden: ", 1, 50);

        //Referencia de la superclase
        Matriz m;
        if (tipo == 1) {
            m = new MatrizDiagonal(entrada.componentes(n, "Diagonal"));
        }else{
            m = new MatrizSimetrica(entrada.datosMatriz("S", n, n));
        }

        mostrar(m);

        System.out.println("1. Determinante");
        System.out.println("2. Inversa");
        System.out.println("3. Modificar elemento");
        System.out.println("4. Clonar");
        System.out.println("5. Transponer");
        System.out.println("6. Traza");
        System.out.println("0. Regresar");

        int op = entrada.entero("Operación: ", 0, 6);
        switch (op) {
            case 1:
                mostrar(m.determinante());
                break;
            case 2:
                mostrar(m.inversa());
                pasos(m.getPasos());
                break;
            case 3:
                editar(m);
                break;
            case 4:
                mostrar(m.clone());
                break;
            case 5:
                mostrar(m.transponer());
                break;
            case 6:
                mostrar(m.traza());
                break;
        }
    }
    
    private void sistema() {
        System.out.println("\nSISTEMAS LINEALES");
        Matriz a = entrada.matriz("A (coeficientes)");
        Vector b = entrada.vector("b (términos independientes)");

        //Construcción del sistema Ax = b
        SistemaLineal sistema = new SistemaLineal(a, b);

        System.out.println("\nSistema:\n" + sistema);

        //Resolver utilizando la biblioteca
        Solucion sol = sistema.resolver();

        mostrar(sol);

        System.out.println("Clasificación: " + sol.getTipo());

        //Comprobar la solución únicamente si existe
        if (sol.getTipo() != TipoSolucion.SIN_SOLUCION) {
            System.out.println("Comprobación A*x = " + a.multiplicar(sol.getValores()));
            System.out.println("b = " + b);
        }

        //Mostrar las operaciones de Gauss-Jordan
        pasos(sol.getPasos());
    }
    
    private void archivos() throws IOException {
        System.out.println("\nARCHIVOS CSV");
        System.out.println("1. Guardar matriz");
        System.out.println("2. Cargar matriz");
        System.out.println("0. Regresar");

        int op = entrada.entero("Operación: ", 0, 2);

        if (op == 1) {
            Matriz m = entrada.matriz("A");

            String ruta = entrada.texto("Ruta CSV: ");

            ArchivoMatriz.guardar(m, ruta);

            System.out.println("Matriz guardada correctamente");
        }else if (op == 2){
            String ruta = entrada.texto("Ruta CSV: ");

            Matriz m = ArchivoMatriz.cargar(ruta);
            mostrar(m);
        }
    }
    
    private void configuracion() {
        System.out.println("\nCONFIGURACIÓN");

        System.out.println("Tolerancia actual: " + config.getTolerancia());
        System.out.println("Decimales actuales: " + config.getDecimales());
        System.out.println("Guardar pasos: "+ config.getGuardarPasos());

        System.out.println("\n1. Modificar tolerancia");
        System.out.println("2. Modificar decimales");
        System.out.println("3. Activar/desactivar pasos");
        System.out.println("4. Restaurar valores iniciales");
        System.out.println("0. Regresar");

        int op = entrada.entero("Opción: ", 0, 4);
        switch (op) {
            case 1:
                double tol = entrada.real("Nueva tolerancia: ");
                if (tol <= 0) {
                    throw new IllegalArgumentException("La tolerancia debe ser mayor que cero");
                }
                config.setTolerancia(tol);
                break;
            case 2:
                config.setDecimales(entrada.entero("Decimales: ", 0, 15));
                break;
            case 3:
                int guardar = entrada.entero("1 = Sí, 0 = No: ", 0, 1);
                config.setGuardarPasos(guardar == 1);
                break;
            case 4:
                config.setTolerancia(Configuracion.TOLERANCIA_INICIAL);
                config.setDecimales(4);
                config.setGuardarPasos(true);
                break;
        }
    }
    
    //Consulta y modifica un elemento de una matriz
    private void editar(Matriz m) {
        int i = entrada.entero("Fila: ", 1, m.getFilas()) - 1;
        int j = entrada.entero("Columna: ", 1, m.getColumnas()) - 1;

        mostrar(m.get(i, j));
        m.set(i, j, entrada.real("Nuevo valor: "));
        mostrar(m);
    }

    //Muestra cualquier objeto utilizando su toString()
    private void mostrar(Object resultado) {
        System.out.println("\nResultado:\n" + resultado);
    }

    //Sobrecarga para mostrar números reales
    private void mostrar(double resultado) {
        System.out.printf(Locale.ROOT,"\nResultado: %." + config.getDecimales() + "f%n", resultado);
    }

    //Recorre la colección de pasos de un procedimiento
    private void pasos(List<Paso> lista) {
        if (lista.isEmpty()) {
            System.out.println("No hay pasos registrados " + "para esta operación");
            return;
        }

        System.out.println("\nPROCEDIMIENTO");
        for (Paso paso : lista) {
            System.out.println(paso + "\n");
        }
    }
}