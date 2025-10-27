package com.core.springbatchchunk.batchactivity;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.StepExecutionListener;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Autowired;

//Tasklet:must implement execution(StepContribution,ChunkContext)
//StepExecutionListener:beforeStep(StepExecution)
public class Processfile implements Tasklet, StepExecutionListener {

    private final static Logger logerObj = LoggerFactory.getLogger(Processfile.class);
    private String cStrmethodname= "";

    //private final Fileprocessormodel fileprocesormodel;
    private final Jsonfileprocessor jsonfileprocesormodel;

    @Autowired
    public Processfile(Jsonfileprocessor jsonfileprocesormodel){

        this.jsonfileprocesormodel = jsonfileprocesormodel;
    }

    @Override
    public void beforeStep(StepExecution stepexecution){
        cStrmethodname = Thread.currentThread().getStackTrace()[1].getMethodName();
        logerObj.info("Inside method:{}, SE.getExitStatus():{},SE.getStepName():{}",
                cStrmethodname,stepexecution.getExitStatus(),stepexecution.getStepName());
    }

    @Override
    public RepeatStatus execute(StepContribution stepcontribution, ChunkContext chunkcontext){
        cStrmethodname = Thread.currentThread().getStackTrace()[1].getMethodName();
        logerObj.info("Inside method:{},SC.getExitStatus:{},SC.getReadCnt:{},SC.getProcesSkipCnt:{}," +
                        "CC.isComplete:{},CC.getJobName:{},CC.getStepName():{}," +
                        "CC.getSystemProperties:{}",
                cStrmethodname,stepcontribution.getExitStatus(),
                stepcontribution.getReadCount(),stepcontribution.getProcessSkipCount(),
                chunkcontext.isComplete(),chunkcontext.getStepContext().getJobName(),
                chunkcontext.getStepContext().getStepName(),
                chunkcontext.getStepContext().getSystemProperties());
        /*getExitStatus:exitCode=EXECUTING;exitDescription=,SC.getReadCnt:0,SC.getProcesSkipCnt:0,
        CC.isComplete:false,CC.getJobName:importJob,CC.getStepName():processFlatfile,
        * */

        try {
            //fileprocessor.fileWriter();
            if (Constants.selectedProcessor.equals(Constants.FileProcessorType.JSONPROCESSOR.toString()))
                jsonfileprocesormodel.fileWriter();

            return RepeatStatus.FINISHED;
        }catch (Exception exception){
            logerObj.error("Inside method:{}, Exception:{}", cStrmethodname,exception.getMessage());
            return RepeatStatus.CONTINUABLE;
        }
    }

    @Override
    public ExitStatus afterStep(StepExecution stepexecution){
        cStrmethodname = Thread.currentThread().getStackTrace()[1].getMethodName();
        logerObj.info("Inside method:{}",cStrmethodname);

        return ExitStatus.COMPLETED;
    }
}
