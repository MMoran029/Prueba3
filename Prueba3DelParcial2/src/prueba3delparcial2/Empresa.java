/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package prueba3delparcial2;

import java.io.IOException;
import java.util.Scanner;

/**
 *
 * @author mjosu
 */
public class Empresa {
    public static void main(String[] args) throws IOException {
        Scanner sc = new Scanner(System.in);
        EmpleadoManager manager = new EmpleadoManager();
        int opcion = 0;

        do {
            System.out.println("\n       MENU PRINCIPAL       ");
            System.out.println("1 Agregar Empleado.");
            System.out.println("2 Listar Empleados NO despedidos.");
            System.out.println("3 Agregar Venta a Empleado");
            System.out.println("4 Pagar Empleado");
            System.out.println("5 Despedir Empleado");
            System.out.println("6 Imprimir Reporte de Empleado");
            System.out.println("7 Salir");
            System.out.print("Escoja una opcion: ");
            opcion = sc.nextInt();

            switch (opcion){
                case 1:
                    System.out.print("Nombre: ");
                    sc.nextLine();
                    String nombre = sc.nextLine();
                    System.out.print("Salario base: ");
                    double salario = sc.nextDouble();
                    manager.addEmployee(nombre, salario);
                    System.out.println("Empleado agregado.");
                    break;

                case 2:
                    System.out.println("    Empleados activos    ");
                    manager.employeeList();
                    break;

                case 3:
                    System.out.print("Codigo del empleado: ");
                    int codVenta = sc.nextInt();
                    System.out.print("Monto de venta: ");
                    double venta = sc.nextDouble();
                    manager.addSalesTo(codVenta, venta);
                    System.out.println("Venta registrada.");
                    break;

                case 4:
                    System.out.print("Codigo del empleado a pagar: ");
                    int codPago = sc.nextInt();
                    manager.payEmployee(codPago);
                    break;

                case 5:
                    System.out.print("Codigo del empleado a despedir: ");
                    int codDespido = sc.nextInt();
                    boolean result = manager.fireEmployee(codDespido);
                    if (!result) System.out.println("No se encontro el empleado o ya fue despedido.");
                    break;

                case 6:
                    System.out.print("Codigo del empleado: ");
                    int codReporte = sc.nextInt();
                    manager.printEmployee(codReporte);
                    break;

                case 7:
                    break;

                default:
                    System.out.println("Opcion invalida.");
            }

        } while (opcion != 7);
    }
}
