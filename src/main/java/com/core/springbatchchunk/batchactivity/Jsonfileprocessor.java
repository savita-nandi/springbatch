package com.core.springbatchchunk.batchactivity;

import com.core.springbatchchunk.model.Filerecord;
//import org.codehaus.jettison.json.JSONObject;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.JSONObject.*;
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

/*7Dec2022:
* Convert Csv to Json: https://csvjson.com/csv2json
* Using Json-simple: https://howtodoinjava.com/java/library/json-simple-read-write-json-examples/;
* */
@Service
public class Jsonfileprocessor {
    private final static Logger logerObj = LoggerFactory.getLogger(Jsonfileprocessor.class);
    private String cStrmethodname= "";
    /*private final String cnstJsonFileToRead="peopledata_100_read.json";
    private final String cnstJsonFileToWrite="peopledata_100_write.json";
    private final String cnstDateFormat="yyyy/MM/dd";
    private final int cnstIntReducedYrs=65;*/

    public List<Filerecord> fileReader(){
        cStrmethodname = Thread.currentThread().getStackTrace()[1].getMethodName();
        logerObj.info("Inside method:{}",cStrmethodname);

        String[] csvlineStr; String[] fullnamesplit;
        List<Filerecord> filerecordList = new ArrayList<>();
        String firstname;
        String lastname;
        String emailid;
        String fullname;
        String strLocaldate;
        int intCount =0;
        final int intActualyear = new GregorianCalendar().get(Calendar.YEAR);
        LocalDate localdateSlash;

        try {
            Resource resource = new ClassPathResource(Constants.JsonFileToRead);
            FileReader filereader = new FileReader(resource.getFile());
            JSONParser jsonparserSimple = new JSONParser();
            Object object = jsonparserSimple.parse(filereader);
            DateTimeFormatter datetimeformaterslash = DateTimeFormatter.ofPattern(Constants.DateFormat, Locale.ENGLISH);

            JSONObject jsonobject = (JSONObject) object;

            /*logerObj.info("Inside method:{},toJSONString:{}, toJSONString:{},jsonobject.keySet():{}," +
                            "jsonobject.values():{}",cStrmethodname,jsonobject.toJSONString(),
                    jsonobject.toString(), jsonobject.keySet(),jsonobject.values());*/
            //jsonarray.keySet(), returns an array:[First and LastName]
            //jsonarray.values(), returns an array, hence double braces: [["Robert Aragon","Ashley Borden","Thomas Conley","Susan Davis","Christopher Diaz","Hannah Jordan","Rick Edwards","Victor Faulkner","Lisa Garrison","Marjorie Green","Mark Hall","Jasper Paul"]]
            //toJSONString OR toJSONString:{"First and LastName":["Robert Aragon","Ashley Borden","Thomas Conley","Susan Davis","Christopher Diaz","Hannah Jordan","Rick Edwards","Victor Faulkner","Lisa Garrison","Marjorie Green","Mark Hall","Jasper Paul"]}
            /*Trouble with forEach() is it is a Consumer,LambdaExpr, and method variables cannot be used to hold
            *any value out of the exprression.
            jsonobject.forEach((key,value) -> {
                logerObj.info("Inside method:{}," +
                    "keyIs:{}, valueIs:{}",cStrmethodname,key.toString(),value.toString());
                //value.toString():["Robert Aragon","Ashley Borden","Thomas Conley","Susan Davis","Christopher Diaz","Hannah Jordan","Rick Edwards","Victor Faulkner","Lisa Garrison","Marjorie Green","Mark Hall","Jasper Paul"]
            });*/

            Set<String> keynameSet = jsonobject.keySet();
            Object[] objArr = jsonobject.values().toArray();//objArr.length=1, as it is referring to the first array and not second JsonArray
            Collection colection = jsonobject.values();//colection.size()=1
            String[] strjsonValues;
            JSONArray jsonarryValues = new JSONArray();
            Iterator<String> itrValuesStr = colection.iterator();
            /*logerObj.info("Inside method:{}," +
                    "objArr.length:{},colection.size():{}",cStrmethodname,objArr.length,colection.size());*/

            for(Object key: keynameSet){
                logerObj.info("Inside method:{},jsonarray.get(key):{}, toString:{}",
                        cStrmethodname,jsonobject.get(key),jsonobject.get(key).toString());
                jsonarryValues= (JSONArray) jsonobject.get(key);
                logerObj.info("Inside method:{},jsonarryValues:{}",
                        cStrmethodname,jsonarryValues.toJSONString());
                for( Object objValue : jsonarryValues){
                    logerObj.info("Inside method:{},objValue:{}",cStrmethodname,objValue);

                    Calendar clndrDateofbirth = new GregorianCalendar();
                    clndrDateofbirth.set(Calendar.YEAR, generateRandomNum(intActualyear - Constants.ReducedYrs, intActualyear));//74
                    cStrmethodname = Thread.currentThread().getStackTrace()[1].getMethodName();
                    localdateSlash = LocalDateTime.ofInstant(clndrDateofbirth.toInstant(), ZoneId.systemDefault()).toLocalDate();//returns: yyyy-MM-dd
                    strLocaldate = datetimeformaterslash.format(localdateSlash);

                    Filerecord filerecordObj = new Filerecord();
                    logerObj.info("Inside method:{},objArr.length:{}",cStrmethodname,objArr.length);
                    fullname = (String)objValue;//(String) objArr[count]; //itrValuesStr.next();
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
                        // do nothing for Json file, but for CSV file Add the header here
                    }
                    filerecordList.add(filerecordObj);
                    intCount++;
                }
            }
            logerObj.info("Inside method:{}, filerecordList.toString():{}",cStrmethodname,
                    filerecordList);
        }catch (Exception exception){
            logerObj.error("Inside method:{}, Exception:{}",cStrmethodname,exception.getMessage());
        }
        return filerecordList;
    }

    public void fileWriter(){
        cStrmethodname = Thread.currentThread().getStackTrace()[1].getMethodName();
        logerObj.info("Inside method:{}",cStrmethodname);
        Path filePath;
        List<Filerecord> filerecordList;
        FileWriter filewriter ;
        JSONParser jsonparser = new JSONParser();
        ObjectMapper objmapper = new ObjectMapper();
        String strJsonarray;
        try {
            filerecordList = fileReader();
            logerObj.info("Inside method:{},filerecordList.toString():{},filerecordList:{}", cStrmethodname,
                    filerecordList.toString(),filerecordList);
            //filerecordList.toString():"[Filerecord(id=id, firstname=firstname, lastname=lastname, emailid=emailid, dateofbirth=dateofbirth), Filerecord(id=1, firstname=Ashley, lastname=Borden, emailid=Ashley.Borden@test.com, dateofbirth=2015/12/16)]"
            //filerecordList:[{"id":"id","firstname":"firstname","lastname":"lastname","emailid":"emailid","dateofbirth":"dateofbirth"},{"id":"1","firstname":"Ashley","lastname":"Borden","emailid":"Ashley.Borden@test.com","dateofbirth":"2015/12/16"}]

            filePath = Paths.get(ClassLoader.getSystemResource(Constants.JsonFileToWrite).toURI());
            logerObj.info("Inside method:{},filePath:{},filePath.toString():{}", cStrmethodname,filePath,filePath.toString());
            // filePath & filePath.toString(): return same file path value
            filewriter = new FileWriter(filePath.toString());

            strJsonarray = objmapper.writerWithDefaultPrettyPrinter().writeValueAsString(filerecordList);
            //logerObj.info(""Inside method:{},strJson:{}",cStrmethodname,strJson);//prints Json in prettyPrint format

            //jsonarray = (JSONArray) object;//do not need JsonArray as it does not have prettyPrint format
            if (jsonparser.parse(strJsonarray) != null)
                filewriter.write(strJsonarray);//jsonarray.toJSONString():this does not have prettyPrint format

            //filewriter.flush();
            filewriter.close();//closes and flushes the stream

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
