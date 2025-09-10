package utils;

import java.io.File;
import java.io.FileInputStream;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class ExcelData 
{
    public static Object[][] readExcelData(String filePath, String sheetName)
    {
        try{
            FileInputStream fis = new FileInputStream(new File(filePath));
            Workbook workbook = new XSSFWorkbook(fis);
            Sheet sheet = workbook.getSheet(sheetName);

            int rowCount = sheet.getPhysicalNumberOfRows(); 
            int colCount = sheet.getRow(0).getLastCellNum();
            System.out.println("Detected columns: " + colCount);

            Object[][] data = new Object[rowCount - 1][colCount];

            for (int i = 1; i < rowCount; i++) 
            {
                Row row = sheet.getRow(i);
                System.out.print("Row " + i + ": ");
                for (int j = 0; j < colCount; j++) 
                {
                    Cell cell = row.getCell(j);
                    String cellValue = cell.toString().trim();
                    System.out.print(cellValue + " | ");
                    data[i - 1][j] = cellValue;
                }
                System.out.println();
            }
            workbook.close();
            fis.close();
            return data;
        } 
        catch (Exception e){
            e.printStackTrace();
            return null;
        }
    }
}
