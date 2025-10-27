package com.core.springbatchchunk.batchactivity;

import com.opencsv.CSVReader;
import com.opencsv.CSVWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

/*18Nov22:
* This Class was initially created with its method data handling ReturnType as String[] from first ref code*/
@Service
public class Fileprocessor {

    private final static Logger logerObj = LoggerFactory.getLogger(Fileprocessor.class);
    private String cStrmethodname= "";

    /*
    * Convert Calendar to LocalDate:https://stackoverflow.com/questions/48983572/convert-calendar-to-localdate;
    * Datetimeformatter: https://stackoverflow.com/questions/12575990/calendar-date-to-yyyy-mm-dd-format-in-java;
    * */
    //@Bean
    public List<String[]> fileReader() {
        cStrmethodname = Thread.currentThread().getStackTrace()[1].getMethodName();
        logerObj.info("Inside method:{}",cStrmethodname);

        String[] csvlineStr; String[] fullnamesplit;
        String[] headerarrStr= {"id","firstname", "lastname","emailid","dateofbirth"};
        List<String[]> csvbodyList = new ArrayList<>();
        String firstname, lastname, emailid,fullname;
        String strLocaldate;
        int intCount =0;
        final int intActualyear = new GregorianCalendar().get(Calendar.YEAR);
        LocalDate localdateSlash;
        try {
            Resource resource = new ClassPathResource("peopledata_100_read.csv");
            //logerObj.info("Inside method:{}, read file","fileReader");
            CSVReader csvreader = new CSVReader(new FileReader(resource.getFile()));
            logerObj.info("Inside method:{}, csvreader.getLinesRead():{}", cStrmethodname, csvreader.getLinesRead());
            //List<String> csvbodyList = csvreader.readAll();

            csvbodyList.add(headerarrStr);
            logerObj.info("Inside method:{}, intActualyear:{}", "fileReader", intActualyear);

            while ((csvlineStr = csvreader.readNext()) != null) {
                Calendar clndrDateofbirth = new GregorianCalendar();
                //logerObj.info("Inside method:{}, clndrDateofbirth-1:{}","fileReader",clndrDateofbirth);
                clndrDateofbirth.set(Calendar.YEAR, generateRandomNum(intActualyear - 65, intActualyear));//74
                //logerObj.info("Inside method:{}, clndrDateofbirth-2:{}","fileReader",clndrDateofbirth);
                DateTimeFormatter datetimeformaterslash = DateTimeFormatter.ofPattern("yyyy/MM/dd", Locale.ENGLISH);
                //DateTimeFormatter datetimeformaterhyphen = DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.ENGLISH);

                //logerObj.info("Inside method:{}, dttimeformater:{}","fileReader",dttimeformater);
                /*String formatedDate = dttimeformater.format(clndrDateofbirth.toInstant());
                logerObj.info("Inside method:{}, formatedDate:{}","fileReader",formatedDate);*/
                //strLocaldate = LocalDateTime.ofInstant(clndrDateofbirth.toInstant(),ZoneId.systemDefault()).toLocalDate().toString();
                //logerObj.info("Inside method:{}, strLocaldate:{}", cStrmethodname,strLocaldate);
                localdateSlash = LocalDateTime.ofInstant(clndrDateofbirth.toInstant(),ZoneId.systemDefault()).toLocalDate();//returns: yyyy-MM-dd
                logerObj.info("Inside method:{}, localdateSlash-noformat:{}", cStrmethodname,localdateSlash);
                strLocaldate = datetimeformaterslash.format(localdateSlash);
                logerObj.info("Inside method:{}, strLocaldate-slash:{}", cStrmethodname,strLocaldate);

                //localdateSlash=null;
                //LocalDate localdateSlash1 = LocalDate.parse(strLocaldate,datetimeformaterslash);
                //logerObj.info("Inside method:{}, localdateSlash1-slash:{}, localdateSlash1.toString():{}", cStrmethodname,
                 //       localdateSlash1, localdateSlash1.toString()); returns:yyyy-MM-dd
                /*dateOnly.format(dttimeformater);
                logerObj.info("Inside method:{}, dateOnly.format():{}, dateOnly.toString():{}", cStrmethodname,
                        dateOnly, dateOnly.toString());*/
                String[] csvlinenewStr = new String[5];
                fullname = csvlineStr[0];
                fullnamesplit = fullname.split(" ");
                firstname = fullnamesplit[0];
                lastname = fullnamesplit[1];
                emailid = firstname.concat(".").concat(lastname).concat("@test.com");
                csvlinenewStr[0] = Integer.toString(intCount);
                csvlinenewStr[1] = firstname;
                csvlinenewStr[2] = lastname;
                csvlinenewStr[3] = emailid;
                csvlinenewStr[4] = strLocaldate; //localdateSlash.toString();
                /*logerObj.info("Inside method:{}, csvlinenewStr value:{}", "fileReader",csvlinenewStr);*/

                if (intCount > 0)//avoid adding the header from Csv file
                    csvbodyList.add(csvlinenewStr);

                logerObj.info("Inside method:{}, csvbodyList value:{}", "fileReader",
                        csvbodyList.get(intCount));
                intCount++;
            }
            csvreader.close();
            /*csvbodyList.forEach(item -> logerObj.info("Inside method:{}, csvbodyList-forEach():item[0]:{}, " +
                            "item[1]:{}, item[2]:{}, item[3]:{}",
                    "fileReader", item[0], item[1], item[2], item[3]));*/
        }catch(Exception exception){
            logerObj.error("Inside method:{}, Exception:{}",cStrmethodname,exception.getMessage());
        }

        return  csvbodyList;
    }

    public void fileWriter() {
        cStrmethodname = Thread.currentThread().getStackTrace()[1].getMethodName();
        logerObj.info("Inside method:{}",cStrmethodname);

        try {
            List<String[]> csvbodyListwrite = fileReader();
            csvbodyListwrite.forEach(item -> logerObj.info("Inside method:{}," +
                            "csvbodyListwrite item[0]:{}, item[1]:{}, item[2]:{}, item[3]:{}",
                    "fileWriter", item[0], item[1], item[2], item[3]));

            /*File needs to physically exist in resources folder.When app is run as spring-boot:run,
            the files are copied to target\classes and read and written there */
            Resource resourcewriter = new ClassPathResource("peopledata_100_write.csv");
            logerObj.info("Inside method:{}, resourcewriter.getURI():{}", "fileWriter", resourcewriter.getURI());
            //getURI returns:file:/C:/Savitha/ijsourcecode/springbatch/springbatchchunk/target/classes/peopledata_100_write.csv
            //CSVWriter csvwriter = new CSVWriter(new FileWriter(resourcewriter.getURI().toString()));
            //csvwriter gives Exception: The filename, directory name, or volume label syntax is incorrect

            //String csvResourcefrmClsLoader = ClassLoader.getSystemClassLoader().getResource("peopledata_100_write.csv").toString();
            //logerObj.info("Inside method:{}, csvResourcefrmClsLoader:{}","fileWriter",csvResourcefrmClsLoader);
            //csvResourcefrmClsLoader:file:/C:/Savitha/ijsourcecode/springbatch/springbatchchunk/target/classes/peopledata_100_write.csv

            //String csvResourcefrmClsLoader2 = ClassLoader.getSystemResource("peopledata_100_write.csv").toURI().toString();
            //logerObj.info("Inside method:{}, csvResourcefrmClsLoader2:{}, toURI():{}","fileWriter",csvResourcefrmClsLoader2,
            //        ClassLoader.getSystemResource("peopledata_100_write.csv").toURI());
            //csvResourcefrmClsLoader2: file:/C:/Savitha/ijsourcecode/springbatch/springbatchchunk/target/classes/peopledata_100_write.csv

            //String csvResourcefrmThread = Thread.currentThread().getClass().getResource("peopledata_100_write.csv").toString();
            //logerObj.info("Inside method:{}, csvResourcefrmThread:{}","fileWriter",Thread.currentThread().getContextClassLoader().getClass());//jdk.internal.loader.ClassLoaders$AppClassLoader@30946e09
            //getContextClassLoader().getClass(): class jdk.internal.loader.ClassLoaders$AppClassLoader

            /*Paths.get(): converts the returned URI object to Path object ie path in filesystem*/
            /*File needs to physically exist in resources folder.When app is run as spring-boot:run,
            the files are copied to target\classes and read and written there */
            Path csvFilepath = Paths.get(ClassLoader.getSystemResource("peopledata_100_write.csv").toURI());
            logerObj.info("Inside method:{}, csvFilepath:{}", "fileWriter", csvFilepath);
            //csvFilepath returns:C:\Savitha\ijsourcecode\springbatch\springbatchchunk\target\classes\peopledata_100_write.csv

            //CSVWriter csvwriter = new CSVWriter(new FileWriter(csvFilepath.toString()));//Here contents are written insode Csv with double-quotes.This works
            /*Below code writes Csv without double-quotes, and also works ie save to Db*/
            CSVWriter csvwriter = new CSVWriter(new FileWriter(csvFilepath.toString()),CSVWriter.DEFAULT_SEPARATOR ,
                    CSVWriter.NO_QUOTE_CHARACTER, CSVWriter.NO_ESCAPE_CHARACTER, CSVWriter.DEFAULT_LINE_END);

            csvwriter.writeAll(csvbodyListwrite);
            csvwriter.flush();
            csvwriter.close();

        }catch(Exception exception){
            logerObj.error("Inside method:{}, Exception:{}",cStrmethodname,exception.getMessage());
        }
    }

    private int generateRandomNum(final int start, final int end) {
        cStrmethodname = Thread.currentThread().getStackTrace()[1].getMethodName();
        logerObj.info("Inside method:{}",cStrmethodname);
        int diff;
        double mathrandom, mathrandomvalue;
        int mathround, returnValue=0;

        try {
            diff = end - start;
            mathrandom = Math.random();//num bw 0-1
            mathrandomvalue = diff * mathrandom;
            mathround = (int) Math.round(mathrandomvalue);
            returnValue = start + mathround;
            cStrmethodname = Thread.currentThread().getStackTrace()[1].getMethodName();
            logerObj.info("InsideMethod:{},diff:{},Math.random:{},mathrandomvalue:{},Math.round():{},returnValue:{}",
                    cStrmethodname, diff, mathrandom, mathrandomvalue, mathround,returnValue);
            /*Returns:diff:65,Math.random:0.2561736301180778,mathrandomvalue:16.651285957675057,Math.round():17,
            returnValue:1974*/
        }catch (Exception exception){
            logerObj.error("Inside method:{}, Exception:{}",cStrmethodname,exception.getMessage());
        }
        return returnValue;
    }

}
