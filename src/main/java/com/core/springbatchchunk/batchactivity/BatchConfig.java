package com.core.springbatchchunk.batchactivity;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.configuration.annotation.JobBuilderFactory;
import org.springframework.batch.core.configuration.annotation.StepBuilderFactory;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.item.database.BeanPropertyItemSqlParameterSourceProvider;
import org.springframework.batch.item.database.JdbcBatchItemWriter;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.mapping.DefaultLineMapper;

import org.springframework.batch.item.file.transform.DelimitedLineTokenizer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.io.ClassPathResource;
import javax.sql.DataSource;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;

import com.core.springbatchchunk.model.Peopledetails;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

/* 21Nov22:
 * ### Create 4 BatchJob and 2 BatchStep tables manually for 
*###NonMemDb:https://docs.spring.io/spring-batch/docs/current/reference/html/schema-appendix.html#metaDataBatchJobInstance;
*###https://docs.spring.io/spring-batch/reference/schema-appendix.html#metaDataSchema
*### for InMemDbs the tables are autocreated
*### https://stackoverflow.com/questions/33249942/spring-batch-framework-auto-create-batch-table
*BtchTable Schemas for MYSQL taht has been created locally: https://github.com/spring-projects/spring-batch/blob/main/spring-batch-core/src/main/resources/org/springframework/batch/core/schema-mysql.sql
* Spring-Batch ChunkNTasklet & Generate sample data: https://www.toptal.com/spring/spring-batch-tutorial;
* Spring batch: https://medium.com/@ChamithKodikara/spring-batch-processing-example-8472d4646f60;
* https://spring.io/guides/gs/batch-processing/;
* Spring batch using Xml config:https://www.digitalocean.com/community/tutorials/spring-batch-example;
* Flatfileitemreader methods:https://howtodoinjava.com/spring-batch/flatfileitemreader-read-csv-example/;
* DefaultLineMapper<>(): configures how each line will be parsed & mapped to diff values
* DelimitedLineTokenizer(): maps cell columns to names
* BeanWrapperFieldSetMapper(): populates the cell values to the Model/Entity
* An Alternate to the Double-braces method:https://www.programcreek.com/java-api-examples/?api=org.springframework.batch.item.file.FlatFileItemReader;
* https://www.petrikainulainen.net/programming/spring-framework/spring-batch-tutorial-reading-information-from-a-file/;
* Interpreting DoubleBraces calls:https://www.geeksforgeeks.org/double-brace-initialization-java/;
*
* Flow() vs Start(): https://self-learning-java-tutorial.blogspot.com/2020/11/spring-batch-flows.html;
* Flow() is used on a Step method which has a sequential tasks to execute.
* Start() is used to call a Step() with a single task.After start(), next() can be used
* [Good]Tasklet vs Chunk Batch processing: https://www.baeldung.com/spring-batch-tasklet-chunk;
* Tasklet example: https://www.javainuse.com/spring/springbatchtasklet;
* */

@Configuration
@EnableBatchProcessing
public class BatchConfig {
    private final static Logger logerObj = LoggerFactory.getLogger(BatchConfig.class);
    private String cStrmethodname;
    //private final Fileprocessormodel fileprocesormodel;
    private final Jsonfileprocessor fileprocesormodel;
    private final JobBuilderFactory jobbuilderfactory;
    private final StepBuilderFactory stepbuilderfactory;
    private final Environment environment;
    @Autowired
    public BatchConfig(Jsonfileprocessor fileprocesormodel, JobBuilderFactory jobbuilderfactory, StepBuilderFactory stepbuilderfactory,
                       Environment environment){
        this.fileprocesormodel = fileprocesormodel;
        cStrmethodname = Thread.currentThread().getStackTrace()[1].getMethodName();
        logerObj.info("Inside method, constructor,BatchConfig :{}",cStrmethodname);
        this.stepbuilderfactory = stepbuilderfactory;
        this.jobbuilderfactory=jobbuilderfactory;
        this.environment = environment;
    }
    /*1Dec22:NOTE: Date in CSV file always has to be in format with '/' slash and not hyphens like:2015/11/25.
    *Open in Notepad, to confirm the format
    * Flatfileitemreader->read():When read(), is executed, the readline is no longer in the instance
    * https://www.programcreek.com/java-api-examples/?api=org.springframework.batch.item.file.FlatFileItemReader;
    *
    * */

    @Bean
    public Job importJob(Jobcompletionlistener jobcompletionlistener, Step jobSteps){
        cStrmethodname = Thread.currentThread().getStackTrace()[1].getMethodName();
        logerObj.info("Inside method:{}",cStrmethodname);

        return jobbuilderfactory.get("importJob")
                .incrementer(new RunIdIncrementer())
                .listener(jobcompletionlistener)
                .start(processFlatfile(fileprocesormodel))
                .next(jobSteps)
                .build();

        /* Below code withoutTasklet
            return jobbuilderfactory.get("importJob")
                .incrementer(new RunIdIncrementer())
                .listener(jobcompletionlistener)
                .flow(jobSteps)
                .end()
                .build();*/
    }

    /*processFlatfile: calls the Bean->processFile->Processfile Tasklet*/
    @Bean
    public Step processFlatfile(Jsonfileprocessor fileprocesormodel){
        return stepbuilderfactory.get("processFlatfile")
                .tasklet(processFile(fileprocesormodel))
                .build();
    }

    @Bean
    public Processfile processFile(Jsonfileprocessor fileprocesormodel){
        return new Processfile(fileprocesormodel);
    }

    @Bean
    public Step jobSteps() {
        cStrmethodname = Thread.currentThread().getStackTrace()[1].getMethodName();
        logerObj.info("Inside method:{}",cStrmethodname);

        return stepbuilderfactory.get("jobSteps")
                .<Peopledetails,Peopledetails> chunk(6)
                .reader(flatfilereader())
                .writer(jdbcWriter())
                .build();
    }

    @Bean
    public FlatFileItemReader<Peopledetails> flatfilereader() {
        cStrmethodname = Thread.currentThread().getStackTrace()[1].getMethodName();
        logerObj.info("Inside method:{}",cStrmethodname);

        FlatFileItemReader<Peopledetails> flatfileitemreader = new FlatFileItemReader<>();
        /*Configure how each file-line will be parsed and mapped to values via LineTokenizer,
        BeanWrapperFieldSetMapper*/
        DefaultLineMapper<Peopledetails> defaultlinemapper = new DefaultLineMapper<>();
        DelimitedLineTokenizer delimitedlinetokenizer = new DelimitedLineTokenizer();
        try {
            flatfileitemreader.setName("peopledetails");
            flatfileitemreader.setResource(new ClassPathResource("peopledata_100_write.csv"));

            /*logerObj.info("Inside method():{}, getUri():{}, getPath():{}",cStrmethodname,
                new ClassPathResource("peopledata_100_write.csv").getURI().toString(),
                new ClassPathResource("peopledata_100_write.csv").getPath().toString());*/
            //getUri():file:/C:/Savitha/ijsourcecode/springbatch/springbatchchunk/target/classes/peopledata_100_write.csv
            //getPath():peopledata_100_write.csv
            flatfileitemreader.setLinesToSkip(1);//skip the headerrow

            delimitedlinetokenizer.setDelimiter(",");
            delimitedlinetokenizer.setNames("id", "firstname", "lastname", "emailid", "dateofbirth");
            defaultlinemapper.setLineTokenizer(delimitedlinetokenizer);
        /* Commented below line, as Datefield has to be explicitly formatted for parsing to work
            defaultlinemapper.setFieldSetMapper(new BeanWrapperFieldSetMapper<Peopledetails>(){
            {
                setTargetType(Peopledetails.class);
            }
        });*/
        /*logerObj.info("Inside method:{}, defualtLinemapper-tokenizerset:{}",cStrmethodname,
                defaultlinemapper.toString());*///returns an object

            /*Below line gets executed during importJob() call*/
            cStrmethodname = Thread.currentThread().getStackTrace()[1].getMethodName();//returns:importJob
            defaultlinemapper.setFieldSetMapper(fieldSet -> {
                Peopledetails peopledetails = new Peopledetails();
                peopledetails.setId(fieldSet.readInt("id"));
                peopledetails.setFirstname(fieldSet.readString("firstname"));
                peopledetails.setLastname(fieldSet.readString("lastname"));
                peopledetails.setEmailid(fieldSet.readString("emailid"));
                String strDateofbirth = fieldSet.readString("dateofbirth");//format is:yyyy/MM/dd

                //strDateofbirth = "1978/11/25";
                /*Formatter does not work with hyphens:yyyy-MM-dd. So far worked with below*/
                DateTimeFormatter datetimeformater = DateTimeFormatter.ofPattern("yyyy/MM/dd", Locale.ENGLISH);
                LocalDate localdateofbirth = LocalDate.parse(strDateofbirth, datetimeformater);//format returned:yyyy-MM-dd
                logerObj.info("Inside method:{}, strDateofBirth:{},localDateofbirth:{}",
                    cStrmethodname,strDateofbirth,localdateofbirth);//returns:strDateofBirth:1958/12/02,localDateofbirth:1958-12-02
                peopledetails.setDateofbirth(localdateofbirth);
                return peopledetails;
            });
            flatfileitemreader.setLineMapper(defaultlinemapper);
            logerObj.info("Inside method:{},Completed flatfilereader()", cStrmethodname);

            /* Looping through flatfileitemreader to check if it has items, and it does.However as many items are read
             * those many items a removed from flatfileitemreader instance*/
            /*flatfileitemreader.setRecordSeparatorPolicy(new DefaultRecordSeparatorPolicy());
            flatfileitemreader.open(new ExecutionContext());
            List<Peopledetails> peopleList = new ArrayList<>();
            Peopledetails peopledetail = null;
            //flatfileitemreader.read();

            peopledetail = flatfileitemreader.read();
            peopleList.add(peopledetail);
            logerObj.info("Inside method:{}, peopleList:{}",cStrmethodname,peopleList.get(0).toString());
            //do {
            //    peopledetail  = flatfileitemreader.read();
            //    if(peopledetail != null)
            //       peopleList.add(peopledetail);
            // } while (peopledetail != null);*/

        }catch(Exception exception){
            logerObj.error("Inside method:{}, Exception:{}",cStrmethodname,exception.getMessage());
        }
        return flatfileitemreader;
    }

    @Bean
    public JdbcBatchItemWriter<Peopledetails> jdbcWriter(){
        cStrmethodname = Thread.currentThread().getStackTrace()[1].getMethodName();
        logerObj.info("Inside method:{}",cStrmethodname);//datasource:HikariDataSource (HikariPool-1)

        JdbcBatchItemWriter<Peopledetails> jdbcbatchitemwriter = new JdbcBatchItemWriter<>();
        jdbcbatchitemwriter.setItemSqlParameterSourceProvider(new BeanPropertyItemSqlParameterSourceProvider<>());
        jdbcbatchitemwriter.setSql("INSERT INTO peopledetails(id,firstname,lastname,emailid,dateofbirth) VALUES (:id,:firstname,:lastname,:emailid,:dateofbirth)");
        jdbcbatchitemwriter.setDataSource(getDatasource());
        return jdbcbatchitemwriter;
        /*return new JdbcBatchItemWriterBuilder<Peopledetails>()
                .itemSqlParameterSourceProvider(new BeanPropertyItemSqlParameterSourceProvider<>())
                .sql("INSERT INTO peopledetails(id,firstname,lastname,emailid,dateofbirth) VALUES (:id,:firstname,:lastname,:emailid,:dateofbirth)")
                .dataSource(datasource)
                .build();*/
    }

    /*2Dec22:
    * Fetch Datasource property rather than pass it to JDBCWriter():
    * https://www.baeldung.com/introduction-to-spring-batch;
    * */
    public DataSource getDatasource(){
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setDriverClassName(Objects.requireNonNull
                (environment.getProperty("spring.datasource.driverClassName")));
        dataSource.setUrl(environment.getProperty("spring.datasource.url"));
        dataSource.setUsername(environment.getProperty("spring.datasource.username"));
        dataSource.setPassword(environment.getProperty("spring.datasource.password"));
        return dataSource;
    }

}
