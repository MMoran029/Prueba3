/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package prueba3delparcial2;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.Calendar;
import java.util.Date;

/**
 *
 * @author mjosu
 */
public class EmpleadoManager {

    private RandomAccessFile rcods, remps;

    public EmpleadoManager() {
        try {
            File mf = new File("company");
            mf.mkdir();
            rcods = new RandomAccessFile("company/codigos.emp", "rw");
            remps = new RandomAccessFile("company/empleados.emp", "rw");
            initCode();
        } catch (IOException e) {
            System.out.println("Error!");
        }
    }

    private void initCode() throws IOException {
        if (rcods.length()==0){
            rcods.writeInt(1);
        }
    }

    private int getCode() throws IOException {
        rcods.seek(0);
        int code = rcods.readInt();
        rcods.seek(0);
        rcods.writeInt(code+1);
        return code;
    }

    public void addEmployee(String name,double salary)throws IOException {
        remps.seek(remps.length());
        int code = getCode();
        remps.writeInt(code);
        remps.writeUTF(name);
        remps.writeDouble(salary);
        remps.writeLong(Calendar.getInstance().getTimeInMillis());
        remps.writeLong(0);
        createEmployeeFolders(code);
    }

    private String employeeFolder(int code) {
        return "company/empleado"+code;
    }

    private RandomAccessFile salesFileFor(int code)throws IOException {
        String dirPadre = employeeFolder(code);
        int year = Calendar.getInstance().get(Calendar.YEAR);
        String dir = dirPadre+"/ventas"+year+".emp";
        return new RandomAccessFile(dir,"rw");
    }

    private RandomAccessFile billsFileFor(int code) throws IOException {
        String dirPadre = employeeFolder(code);
        String dir = dirPadre+"/recibos.emp";
        return new RandomAccessFile(dir,"rw");
    }

    private void createYearSaleFileFor(int code) throws IOException {
        RandomAccessFile rventa = salesFileFor(code);
        if (rventa.length()==0) {
            for (int mes=0;mes<12;mes++){
                rventa.writeDouble(0);
                rventa.writeBoolean(false);
            }
        }
    }

    private void createEmployeeFolders(int code)throws IOException {
        File dir = new File(employeeFolder(code));
        dir.mkdir();
        createYearSaleFileFor(code);
    }

    public void employeeList() throws IOException {
        remps.seek(0);
        while (remps.getFilePointer()<remps.length()) {
            int code = remps.readInt();
            String name = remps.readUTF();
            double salary = remps.readDouble();
            Date dateH = new Date(remps.readLong());
            if (remps.readLong()==0) {
                System.out.println(code+" - "+name+" - "+salary+"$ - "+dateH);
            }
        }
    }

    private boolean isEmployeeActive(int code) throws IOException {
        remps.seek(0);
        while (remps.getFilePointer()<remps.length()) {
            int cod = remps.readInt();
            remps.readUTF();
            remps.skipBytes(8);
            long fechaDespido = remps.readLong();
            if (fechaDespido==0 && cod==code) {
                return true;
            }
        }
        return false;
    }

    public boolean fireEmployee(int code) throws IOException {
        remps.seek(0);
        while (remps.getFilePointer()<remps.length()) {
            int cod = remps.readInt();
            String name = remps.readUTF();
            remps.skipBytes(8);
            long posDespido = remps.getFilePointer();
            long fechaDespido = remps.readLong();
            if (cod==code && fechaDespido==0) {
                remps.seek(posDespido);
                remps.writeLong(new Date().getTime());
                System.out.println("Despidiendo a: "+cod+" - "+name);
                return true;
            }
        }
        return false;
    }

    public void addSalesTo(int code,double ven) throws IOException{
        if (isEmployeeActive(code)){
            RandomAccessFile sales = salesFileFor(code);
            int pos = Calendar.getInstance().get(Calendar.MONTH)*9;
            sales.seek(pos);
            double monto = sales.readDouble();
            sales.seek(pos);
            sales.writeDouble(monto+ven);
        }
    }

    public boolean isEmployeePayed(int code) throws IOException {
        RandomAccessFile sales = salesFileFor(code);
        int month = Calendar.getInstance().get(Calendar.MONTH);
        int pos = month*9;
        sales.seek(pos);
        sales.skipBytes(8);
        return sales.readBoolean();
    }

    public void payEmployee(int code) throws IOException {
        if (!isEmployeeActive(code)||isEmployeePayed(code)) {
            System.out.println("No se pudo pagar");
            return;
        }

        int year = Calendar.getInstance().get(Calendar.YEAR);
        int month = Calendar.getInstance().get(Calendar.MONTH);

        RandomAccessFile sales = salesFileFor(code);
        int salesPos = month*9;
        sales.seek(salesPos);
        double ventas = sales.readDouble();

        remps.seek(0);
        String nombre = "";
        double salarioBase = 0;
        while (remps.getFilePointer()<remps.length()) {
            int cod = remps.readInt();
            String name = remps.readUTF();
            double salary = remps.readDouble();
            remps.skipBytes(16);
            if (cod==code){
                nombre = name;
                salarioBase = salary;
                break;
            }
        }

        double sueldo = salarioBase+(ventas*0.10);
        double deduccion = sueldo*0.035;
        double total = sueldo-deduccion;

        RandomAccessFile bills = billsFileFor(code);
        bills.seek(bills.length());
        bills.writeLong(Calendar.getInstance().getTimeInMillis());
        bills.writeDouble(sueldo);
        bills.writeDouble(deduccion);
        bills.writeInt(year);
        bills.writeInt(month);

        sales.seek(salesPos+8);
        sales.writeBoolean(true);

        System.out.println("Empleado "+nombre+" se le pago Lps. "+total);
    }

    public void printEmployee(int code) throws IOException {
        remps.seek(0);
        boolean found = false;
        String nombre = "";
        double salario = 0;
        Date fechaContratacion=null;

        while (remps.getFilePointer()<remps.length()) {
            int cod = remps.readInt();
            String name = remps.readUTF();
            double salary = remps.readDouble();
            long hire = remps.readLong();
            remps.skipBytes(8);
            if (cod==code){
                nombre = name;
                salario = salary;
                fechaContratacion = new Date(hire);
                found = true;
                break;
            }
        }

        if (!found){
            System.out.println("Empleado no encontrado.");
            return;
        }

        Calendar cal = Calendar.getInstance();
        cal.setTime(fechaContratacion);
        System.out.println("Codigo: "+code+" Nombre: "+nombre+" Salario: "+salario+
                " Fecha de contratacion: "+cal.get(Calendar.DAY_OF_MONTH)+"/"+
                (cal.get(Calendar.MONTH)+1)+"/"+cal.get(Calendar.YEAR));

        RandomAccessFile sales = salesFileFor(code);
        sales.seek(0);
        double totalAnual = 0;
        for (int mes=0;mes<12;mes++) {
            double ventasMes = sales.readDouble();
            sales.skipBytes(1);
            totalAnual += ventasMes;
            System.out.println("Mes "+(mes+1)+" : "+ventasMes);
        }

        System.out.println("Total de ventas del año: "+totalAnual);

        RandomAccessFile bills = billsFileFor(code);
        bills.seek(0);
        int totalPagos = 0;
        long billRecordSize = 8+8+8+4+4;
        while (bills.getFilePointer()<bills.length()) {
            bills.skipBytes((int) billRecordSize);
            totalPagos++;
        }
        System.out.println("Total de pagos realizados: "+totalPagos);
    }
}
