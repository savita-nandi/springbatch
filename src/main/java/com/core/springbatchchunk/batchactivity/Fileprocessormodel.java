package com.core.springbatchchunk.batchactivity;

import com.core.springbatchchunk.model.Filerecord;
import com.opencsv.CSVReader;
import com.opencsv.CSVWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.FileReader;
import java.io.FileWriter;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

/*6Dec22:
* This Class is currently being used.It is a copy of Fileprocessor only with its method ReturnType being of
* Type Filerecord instead of String[].Handling Entity datatype I presume would be simpler when handling large
* datasets*/
@Service
public class Fileprocessormodel {

    private final static Logger logerObj = LoggerFactory.getLogger(Fileprocessormodel.class);
    private String cStrmethodname= "";

    /*
    * Convert Calendar to LocalDate:https://stackoverflow.com/questions/48983572/convert-calendar-to-localdate;
    * Datetimeformatter: https://stackoverflow.com/questions/12575990/calendar-date-to-yyyy-mm-dd-format-in-java;
    * */
    //@Bean
    public List<Filerecord> fileReader() {
        cStrmethodname = Thread.currentThread().getStackTrace()[1].getMethodName();
        logerObj.info("Inside method:{}",cStrmethodname);

        String[] csvlineStr; String[] fullnamesplit;
        List<Filerecord> filerecordList = new ArrayList<>();
        String firstname, lastname, emailid,fullname;
        String strLocaldate;
        int intCount =0;
        final int intActualyear = new GregorianCalendar().get(Calendar.YEAR);
        LocalDate localdateSlash;

        try {
            Resource resource = new ClassPathResource("peopledata_100_read.csv");
            //logerObj.info("Inside method:{}, read file","fileReader");
            CSVReader csvreader = new CSVReader(new FileReader(resource.getFile()));
            logerObj.info("Inside method:{}, csvreader.getLinesRead():{}",
                    cStrmethodname, csvreader.getLinesRead());
            //List<String> csvbodyList = csvreader.readAll();

            logerObj.info("Inside method:{}, intActualyear:{}", cStrmethodname, intActualyear);

            while ((csvlineStr = csvreader.readNext()) != null) {
                Calendar clndrDateofbirth = new GregorianCalendar();
                //logerObj.info("Inside method:{}, clndrDateofbirth-1:{}",cStrmethodname,clndrDateofbirth);
                clndrDateofbirth.set(Calendar.YEAR, generateRandomNum(intActualyear - 65, intActualyear));//74
                cStrmethodname = Thread.currentThread().getStackTrace()[1].getMethodName();
                //logerObj.info("Inside method:{}, clndrDateofbirth-2:{}",cStrmethodname,clndrDateofbirth);
                DateTimeFormatter datetimeformaterslash = DateTimeFormatter.ofPattern("yyyy/MM/dd", Locale.ENGLISH);

                //logerObj.info("Inside method:{}, dttimeformater:{}",cStrmethodname,dttimeformater);
                /*String formatedDate = dttimeformater.format(clndrDateofbirth.toInstant());
                logerObj.info("Inside method:{}, formatedDate:{}",cStrmethodname,formatedDate);*/
                //strLocaldate = LocalDateTime.ofInstant(clndrDateofbirth.toInstant(),ZoneId.systemDefault()).toLocalDate().toString();
                //logerObj.info("Inside method:{}, strLocaldate:{}", cStrmethodname,strLocaldate);
                localdateSlash = LocalDateTime.ofInstant(clndrDateofbirth.toInstant(),ZoneId.systemDefault()).toLocalDate();//returns: yyyy-MM-dd
                //logerObj.info("Inside method:{}, localdateSlash-noformat:{}", cStrmethodname,localdateSlash);
                strLocaldate = datetimeformaterslash.format(localdateSlash);
                //logerObj.info("Inside method:{}, strLocaldate-slash:{}", cStrmethodname,strLocaldate);

                //localdateSlash=null;
                //LocalDate localdateSlash1 = LocalDate.parse(strLocaldate,datetimeformaterslash);
                //logerObj.info("Inside method:{}, localdateSlash1-slash:{}, localdateSlash1.toString():{}", cStrmethodname,
                 //       localdateSlash1, localdateSlash1.toString()); returns:yyyy-MM-dd
                /*dateOnly.format(dttimeformater);
                logerObj.info("Inside method:{}, dateOnly.format():{}, dateOnly.toString():{}", cStrmethodname,
                        dateOnly, dateOnly.toString());*/
                Filerecord filerecordObj = new Filerecord();
                fullname = csvlineStr[0];
                fullnamesplit = fullname.split(" ");
                firstname = fullnamesplit[0];
                lastname = fullnamesplit[1];
                emailid = firstname.concat(".").concat(lastname).concat("@test.com");

                if (intCount > 0) {
                    filerecordObj.setId(Integer.toString(intCount));//csvlinenewStr[0] = Integer.toString(intCount);
                    filerecordObj.setFirstname(firstname);//csvlinenewStr[1] = firstname;
                    filerecordObj.setLastname(lastname);//csvlinenewStr[2] = lastname;
                    filerecordObj.setEmailid(emailid);//csvlinenewStr[3] = emailid;
                    filerecordObj.setDateofbirth(strLocaldate);//csvlinenewStr[4] = strLocaldate; //localdateSlash.toString();
                    /*logerObj.info("Inside method:{}, csvlinenewStr value:{}", cStrmethodname,csvlinenewStr);*/
                }else{
                    //Add the header from Csv file, here
                    filerecordObj.setId("id");//csvlinenewStr[0] = Integer.toString(intCount);
                    filerecordObj.setFirstname("firstname");//csvlinenewStr[1] = firstname;
                    filerecordObj.setLastname("lastname");//csvlinenewStr[2] = lastname;
                    filerecordObj.setEmailid("emailid");//csvlinenewStr[3] = emailid;
                    filerecordObj.setDateofbirth("dateofbirth");
                }
                filerecordList.add(filerecordObj);

                /*logerObj.info("Inside method:{}, filerecordList value:{}", cStrmethodname,
                        filerecordList.get(intCount));*/
                intCount++;
            }
            csvreader.close();
           logerObj.info("Inside method:{}, filerecordList.toString():{}",cStrmethodname,
                   filerecordList);
        }catch(Exception exception){
            logerObj.error("Inside method:{}, Exception:{}",cStrmethodname,exception.getMessage());
        }
        return  filerecordList;
    }

    /*2Dec22:
    *Remove double-quotes when writeing to Csv:https://stackoverflow.com/questions/54986050/remove-double-quotes-from-csv-while-using-open-csv;
    */
    public void fileWriter() {
        cStrmethodname = Thread.currentThread().getStackTrace()[1].getMethodName();
        logerObj.info("Inside method:{}",cStrmethodname);

        try {
            //List<String[]> csvbodyListwrite = fileReader();
            List<Filerecord> filerecordList = fileReader();
            logerObj.info("Inside method:{},filerecordList-value:{}",cStrmethodname,filerecordList.toString());

            /*File needs to physically exist in resources folder.When app is run as spring-boot:run,
            the files are copied to target\classes and read and written there */
            Resource resourcewriter = new ClassPathResource("peopledata_100_write.csv");
            logerObj.info("Inside method:{}, resourcewriter.getURI():{}", cStrmethodname, resourcewriter.getURI());
            //getURI returns:file:/C:/Savitha/ijsourcecode/springbatch/springbatchchunk/target/classes/peopledata_100_write.csv
            //CSVWriter csvwriter = new CSVWriter(new FileWriter(resourcewriter.getURI().toString()));
            //csvwriter gives Exception: The filename, directory name, or volume label syntax is incorrect

            //String csvResourcefrmClsLoader = ClassLoader.getSystemClassLoader().getResource("peopledata_100_write.csv").toString();
            //logerObj.info("Inside method:{}, csvResourcefrmClsLoader:{}",cStrmethodname,csvResourcefrmClsLoader);
            //csvResourcefrmClsLoader:file:/C:/Savitha/ijsourcecode/springbatch/springbatchchunk/target/classes/peopledata_100_write.csv

            //String csvResourcefrmClsLoader2 = ClassLoader.getSystemResource("peopledata_100_write.csv").toURI().toString();
            //logerObj.info("Inside method:{}, csvResourcefrmClsLoader2:{}, toURI():{}",cStrmethodname,csvResourcefrmClsLoader2,
            //        ClassLoader.getSystemResource("peopledata_100_write.csv").toURI());
            //csvResourcefrmClsLoader2: file:/C:/Savitha/ijsourcecode/springbatch/springbatchchunk/target/classes/peopledata_100_write.csv

            //String csvResourcefrmThread = Thread.currentThread().getClass().getResource("peopledata_100_write.csv").toString();
            //logerObj.info("Inside method:{}, csvResourcefrmThread:{}",cStrmethodname,Thread.currentThread().getContextClassLoader().getClass());//jdk.internal.loader.ClassLoaders$AppClassLoader@30946e09
            //getContextClassLoader().getClass(): class jdk.internal.loader.ClassLoaders$AppClassLoader

            /*Paths.get(): converts the returned URI object to Path object ie path in filesystem*/
            /*File needs to physically exist in resources folder.When app is run as spring-boot:run,
            the files are copied to target\classes and read and written there */
            Path csvFilepath = Paths.get(ClassLoader.getSystemResource("peopledata_100_write.csv").toURI());
            logerObj.info("Inside method:{}, csvFilepath:{}", cStrmethodname, csvFilepath);
            //csvFilepath returns:C:\Savitha\ijsourcecode\springbatch\springbatchchunk\target\classes\peopledata_100_write.csv

            //CSVWriter csvwriter = new CSVWriter(new FileWriter(csvFilepath.toString()));//Here contents are written insode Csv with double-quotes.This works
            /*Below code writes Csv without double-quotes, and also works ie save to Db*/
            CSVWriter csvwriter = new CSVWriter(new FileWriter(csvFilepath.toString()),CSVWriter.DEFAULT_SEPARATOR ,
                    CSVWriter.NO_QUOTE_CHARACTER, CSVWriter.NO_ESCAPE_CHARACTER, CSVWriter.DEFAULT_LINE_END);
            logerObj.info("Inside method:{}, csvwriter-setup:{}", cStrmethodname, csvwriter);

            filerecordList.forEach(filerecord -> {
                logerObj.info("Inside method:{}, filerecord:{}",cStrmethodname,filerecord);//Filerecord(id=0, firstname=First, lastname=and, emailid=First.and@test.com, dateofbirth=1958/12/02)

                String[] strArr = new String[5]; //filerecord.;
                strArr[0]=filerecord.getId();strArr[1]= filerecord.getFirstname();strArr[2]=filerecord.getLastname();
                strArr[3]=filerecord.getEmailid();strArr[4]=filerecord.getDateofbirth();

                /*logerObj.info("Inside method:{}, List.of(filerecord):{}, List.of(filerecord).toArray():{}",
                        cStrmethodname,List.of(filerecord), List.of(filerecord).toArray());*/
                /*Returns:List.of(filerecord):[Filerecord(id=id,firstname=firstname,lastname=lastname,emailid=emailid,dateofbirth=dateofbirth)],
                *List.of(filerecord).toArray():[Filerecord(id=id,firstname=firstname,lastname=lastname,emailid=emailid,
                * dateofbirth=dateofbirth)]
                * */

                /*logerObj.info("Inside method:{}, asList(strArr):{},asList(filerecord):{}",
                        cStrmethodname,Arrays.asList(strArr),Arrays.asList(filerecord));*/
                /*Returns:asList(strArr):[1, Robert, Aragon, Robert.Aragon@test.com, 1970/12/06]
                *asList(filerecord):[Filerecord(id=1, firstname=Robert, lastname=Aragon,
                * emailid=Robert.Aragon@test.com, dateofbirth=1970/12/06)]*/

               //String strArr[] = listTest.stream().toArray(new String[4]);
               //List<String[]> output = list.stream().map(TestDto::toStringArray).collect(Collectors.toList());
               //String strArr[]= (String[])listTest.toArray(new String[5]);
               //String filerecordStrArr[] = List.of(filerecord).toArray(new String[5]);

               csvwriter.writeNext(strArr);
           });
           //Arrays.asList(filerecord).toArray(new String[5]);
           //Arrays.copyOf(filerecord, 5, String[].class);
            // csvwriter.writeAll(filerecordList);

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
            mathrandom = Math.random();//returns positive number bw 0-1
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
