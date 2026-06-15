package Modelo;

import java.time.LocalDateTime;
import java.util.Scanner;

/*
En esta clase de validaciones se aplica el principio SOLID SRP, pues separamos la lógica de validar en una clase a parte que se encarga única y exclusivamente de eso.
Lo apliqué para evitar andar poniendo validaciones manualmente cada vez que necesite, haciendo el código más ordenado y 
*/

public class Validaciones {
    private final Scanner scanner = new Scanner(System.in);

    public long leerLong (String msg) {
        System.out.print (msg);
        String aux = scanner.nextLine();
        long x;
        try {
            x = Long.parseLong(aux);
        }
        catch (Exception NumberFormatException) {
            System.out.println ("Lo ingresado no es un entero, intente nuevamente.");
            x = leerLong(msg);
        }
        return x;
    }

    public long leerLong (String aux, String msg) {
        System.out.print (msg);
        long x;
        try {
            x = Long.parseLong(aux);
        }
        catch (Exception NumberFormatException) {
            System.out.println ("Lo ingresado no es un entero, intente nuevamente.");
            x = leerLong(msg);
        }
        return x;
    }

    public int leerInt (String msg) {
        System.out.print (msg);
        String aux = scanner.nextLine();
        int x;
        try {
            x = Integer.parseInt (aux);
        }
        catch (Exception NumberFormatException) {
            System.out.println ("Lo ingresado no es un entero, intente nuevamente.");
            x = leerInt(msg);
        }
        return x;
    }

    public int leerInt (String aux, String msg) {
        int x;
        try {
            x = Integer.parseInt (aux);
        }
        catch (Exception NumberFormatException) {
            System.out.println ("Lo ingresado no es un entero, intente nuevamente.");
            x = leerInt(msg);
        }
        return x;
    }

    public double leerDouble (String msg) {
        System.out.print (msg);
        String aux = scanner.nextLine();
        double x;
        try {
            x = Double.parseDouble (aux);
        }
        catch (Exception NumberFormatException) {
            System.out.println ("Lo ingresado no es un numero real, intente nuevamente.");
            x = leerDouble (msg);
        }
        return x;
    }
    
    public String texto (String msg) {
        System.out.print (msg);
        String title = scanner.nextLine();
        if (title.length() < 2) {
            System.out.println("El título es muy corto, por favor ingrese uno con 2 caracteres o más.");
            return texto (msg);
        }
        else if (!title.matches(".*[\\p{L}\\p{N}].*")) {
            System.out.println("El título solo tiene caracteres especiales, por favor ingrese al menos una letra y/o número.");
            return texto (msg);
        }
        return title;
    }

    public long constrain (long min, long max, String msg) {
        long leer = leerLong (msg);
        if (leer < min || leer > max) {
            System.out.println ("El número ingresado no está aceptado, intente nuevamente.");
            leer = constrain (min, max, msg);
        }
        return leer;
    }

    public long constrain (long x, long min, long max, String msg) {
        if (x < min || x > max) {
            System.out.println ("El número ingresado no está aceptado, intente nuevamente.");
            x = constrain (min, max, msg);
        }
        return x;
    }

    public int constrain (int min, int max, String msg) {
        int leer = leerInt (msg);
        if (leer < min || leer > max) {
            if (leer < min) System.out.println ("El número ingresado es menor a " + min + ", intente nuevamente.");
            else System.out.println ("El número ingresado es mayor a " + max + ", intente nuevamente.");
            leer = constrain (min, max, msg);
        }
        return leer;
    }

    public LocalDateTime leerFecha () {
        String temp = "", fecha = "";
        long max, ano = constrain (1900, 2100, "Ingrese el año (AAAA), entre 1900 y 2100: ");
        temp = String.valueOf(ano);
        fecha += temp;
        temp = String.valueOf(constrain (0, 12, "Ingrese el mes (MM): "));
        if (temp.length() == 1) temp = "0" + temp;
        if (temp.equals("01") || temp.equals("03") || temp.equals("05") || temp.equals("07") || temp.equals("08") || temp.equals("10") || temp.equals ("12")) max = 31;
        else if (temp.equals("04") || temp.equals("06") || temp.equals("09") || temp.equals("11")) max = 30;
        else
            if (((ano % 4) == 0 && (ano % 100) != 0) || (ano % 400) == 0) max = 29;
            else max = 28;
        fecha += "-" + temp;
        temp = String.valueOf(constrain (1, max, "Ingrese el dia (DD), entre 1 y " + max +": "));
        if (temp.length() == 1) temp = "0" + temp;
        fecha += "-" + temp;
        temp = String.valueOf(constrain (0, 23, "Ingrese la hora (HH) en formato militar: "));
        if (temp.length() == 1) temp = "0" + temp;
        fecha += "T" + temp;
        temp = String.valueOf(constrain (0, 59, "Ingrese los minutos (MM): "));
        if (temp.length() == 1) temp = "0" + temp;
        fecha += ":" + temp + ":00";
        return LocalDateTime.parse (fecha);
    }
}