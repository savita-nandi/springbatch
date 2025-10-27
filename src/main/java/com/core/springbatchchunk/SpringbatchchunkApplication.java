package com.core.springbatchchunk;

//import com.core.springbatchchunk.batchactivity.Fileprocessor;
//import com.core.springbatchchunk.batchactivity.Fileprocessor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;


/*25Nov2022:
* How to refer a Fileprocessor instance inside Static main(), using Static & Autowired/PostConstruct
* https://stackoverflow.com/questions/17659875/autowired-and-static-method;
* PENDING: Currently Fileprocessor methods can be called statically via main.However with the BatchConfig
* using @Configuration, its class methods are called prior to Fileprocessor. Hence find a way to include
* Fileprocessor within the BatchpConfig as probably a Tasklet
* */

@SpringBootApplication()
public class SpringbatchchunkApplication {

	private final static Logger logerObj = LoggerFactory.getLogger(SpringbatchchunkApplication.class);
	private final String cStrmethodname = "";

	//private static Fileprocessor fileprocessor;
	//@Autowired
	//private Fileprocessor fileprocessorAutowired;

	public SpringbatchchunkApplication() {
		logerObj.info("Inside method:{}", "SpringBootApp plainConstructor->SpringbatchchunkApplication()");
	}

	/*PostConstruct: is called after fileprocessorAutowired is injected at runtime */
	/*@PostConstruct
	public void initializeParams(){
		//SpringbatchchunkApplication.fileprocessor = fileprocessorAutowired;
		logerObj.info("Inside method:{}", "SpringBootApp PostConstruct->SpringbatchchunkApplication()");
	}*/

	/*@Autowired
	public SpringbatchchunkApplication(Fileprocessor fileprocessor) {
		this.fileprocessor = fileprocessor;
		logerObj.info("Inside method:{}", "SpringBootApp Autowired->SpringbatchchunkApplication()");
	}*/

	public static void main(String[] args) {
		logerObj.info("Inside method:{}", "SpringBootApp->main()");
		SpringApplication.run(SpringbatchchunkApplication.class, args);
		try {
			//fileprocessor.fileWriter();
			logerObj.info("Inside method:{}", "SpringBootApp->main(), completed fileWriter()");

		} catch (Exception ex) {
			logerObj.error("Inside method:{}, Exception:{}", "main()", ex.getMessage());
		}
	}


}
