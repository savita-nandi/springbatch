package com.core.springbatchchunk.batchactivity;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Constants {
    private final static Logger logerObj = LoggerFactory.getLogger(Constants.class);
    private String cStrmethodname;
    public static final String JsonFileToRead="peopledata_100_read.json";
    public static final String JsonFileToWrite="peopledata_100_write.json";

    public static final String CsvFileToRead="peopledata_100_read.csv";
    public static final String CsvFileToWrite="peopledata_100_write.csv";
    public static String batchFileToRead;
    public static String fileToWrite;

    public static String DateFormat="yyyy/MM/dd";
    public static int ReducedYrs=65;
    public static String selectedProcessor="JSONPROCESSOR";

    public enum FileProcessorType
    { CSVPROCESSOR,CSVPROCESSORMODEL,JSONPROCESSOR}

    public Constants(String filetoread, String filetowrite){
        cStrmethodname = Thread.currentThread().getStackTrace()[1].getMethodName();
        logerObj.info("Inside method, constructor,Constants :{}",cStrmethodname);
        this.batchFileToRead= filetoread;
        this.fileToWrite = filetowrite;

    }
}
