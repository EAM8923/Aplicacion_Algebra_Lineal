package aplicacion;

import java.util.Scanner;

import nucleo.Matriz;
import nucleo.Vector;

public class Entrada implements AutoCloseable {

    private final Scanner teclado = new Scanner(System.in);

    //Solicita una cadena de texto
    public String texto(String mensaje) {
        System.out.print(mensaje);

        if (!teclado.hasNextLine()) {
            throw new FinEntrada();
        }

        return teclado.nextLine().trim();
    }

    //Solicita un entero dentro de un rango
    public int entero(String mensaje, int minimo, int maximo) {
        while (true) {
            try {
                int valor = Integer.parseInt(texto(mensaje));
                if (valor >= minimo && valor <= maximo) {
                    return valor;
                }
            } catch (NumberFormatException e) {
                //Se vuelve a solicitar el número
            }

            System.out.println("Ingrese un entero entre " + minimo + " y " + maximo);
        }
    }

    //Solicita un número real
    public double real(String mensaje) {
        while (true) {
            try {
                double valor = Double.parseDouble(texto(mensaje));

                if (Double.isFinite(valor)) {
                    return valor;
                }

            } catch (NumberFormatException e) {
                //Se vuelve a solicitar el número
            }
            System.out.println("Ingrese un número real válido");
        }
    }

    //Solicita los elementos de un arreglo unidimensional
    public double[] componentes(int n, String nombre) {
        double[] datos = new double[n];

        for (int i = 0; i < n; i++) {
            datos[i] = real(nombre + "[" + (i + 1) + "] = ");
        }

        return datos;
    }

    //Solicita los elementos de un arreglo bidimensional
    public double[][] datosMatriz(String nombre, int f, int c) {
        double[][] datos = new double[f][c];

        for (int i = 0; i < f; i++) {
            for (int j = 0; j < c; j++) {
                datos[i][j] = real(nombre + "[" + (i + 1) + "," + (j + 1) + "] = ");
            }
        }
        return datos;
    }

    //Construye una matriz con los datos del usuario
    public Matriz matriz(String nombre) {
        System.out.println("Matriz " + nombre);

        int f = entero("Filas: ", 1, 50);
        int c = entero("Columnas: ", 1, 50);

        return new Matriz(datosMatriz(nombre, f, c));
    }

    //Construye un vector con los datos del usuario
    public Vector vector(String nombre) {
        int n = entero("Tamaño de " + nombre + ": ", 1, 50);
        return new Vector(componentes(n, nombre));
    }

    @Override
    public void close() {
        teclado.close();
    }

    // Excepción para cuando se cierra la entrada
    public static class FinEntrada extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }
}