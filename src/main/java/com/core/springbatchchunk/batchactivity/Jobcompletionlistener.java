package com.core.springbatchchunk.batchactivity;

import com.core.springbatchchunk.model.Peopledetails;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.listener.JobExecutionListenerSupport;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/*1Dec2022:
*Different ways of using JdbcTemplate:https://mkyong.com/spring/spring-jdbctemplate-querying-examples/;
*
* */
@Component
public class Jobcompletionlistener extends JobExecutionListenerSupport {
    private final static Logger logerObj = LoggerFactory.getLogger(Jobcompletionlistener.class);
    private String cStrmethodname= "";
    private final JdbcTemplate jdbctemplate;

    @Autowired
    public Jobcompletionlistener(JdbcTemplate jdbctemplate){
        this.jdbctemplate = jdbctemplate;
    }

    @Override
    public void afterJob(JobExecution jobexecution){
        cStrmethodname = Thread.currentThread().getStackTrace()[1].getMethodName();
        logerObj.info("Inside method:{}",cStrmethodname);

        if (jobexecution.getStatus() == BatchStatus.COMPLETED)
        {
            logerObj.info("Inside method:{}, job completed",cStrmethodname);
            DateTimeFormatter datetimeformater = DateTimeFormatter.ofPattern("yyyy/MM/dd", Locale.ENGLISH);
            String sqlStr = "Select id,firstname,lastname,emailid,dateofbirth from peopledetails";
            /* Below queriy gives sql error as 'dateofbirth' field does not exist
                String sqlStr = "Select id,firstname,lastname,emailid,PARSEDATETIME(dateofbirth,'yyyy-MM-dd') from peopledetails";
             */

            /*Below code works perfectly with min lines of code
                List<Peopledetails> listPeopledetails = jdbctemplate.query(sqlStr,
                    new BeanPropertyRowMapper<>(Peopledetails.class));
            */

            List<Peopledetails> listPeopledetails = jdbctemplate.query(sqlStr,(rs, rowNum) -> {
                Peopledetails peopledetails = new Peopledetails();
                peopledetails.setId(rs.getInt("id"));
                peopledetails.setFirstname(rs.getString("firstname"));
                peopledetails.setLastname(rs.getString("lastname"));
                peopledetails.setEmailid(rs.getString("emailid"));
                LocalDate localDate1 =rs.getDate("dateofbirth").toLocalDate();// "2015/11/20";
                String strDate = localDate1.format(datetimeformater);
                LocalDate localdate2 = LocalDate.parse(strDate,datetimeformater);
                peopledetails.setDateofbirth(localdate2);
                return peopledetails;
            });

            listPeopledetails.forEach(people -> {
                logerObj.info("People found are :{}",people.toString());
            });

            /* Below code always gave an error as unable to parse text:2015-11-25, reason being LocalDate can parse
            date-format:yyyy/MM/dd and not ones with hyphen as stored in the Db.
            jdbctemplate.query(sqlStr, (rs,row) ->
                    new Peopledetails(
                            rs.getInt("id"),
                            rs.getString("firstname"),
                            rs.getString("lastname"),
                            rs.getString("emailid"),
                            //LocalDate.parse(rs.getDate("dateofbirth").toString(),datetimeformater))
                            LocalDate.parse(rs.getTimestamp("dateofbirth").toString(),datetimeformater))                    )
                    .forEach(people -> logerObj.info("Found person in database:{}",people.toString()));*/
        }
    }

}
