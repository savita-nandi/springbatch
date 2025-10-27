/*15Nov22:Adding the H2 configurations in Yaml creates the mv.db file*/
DROP TABLE IF EXISTS peopledetails;
CREATE TABLE peopledetails (
id BIGINT AUTO_INCREMENT  PRIMARY KEY,  
firstname VARCHAR(100) NOT NULL,
lastname VARCHAR(100) NOT NULL,
emailid VARCHAR(100) NOT NULL,
dateofbirth TIMESTAMP,
createdatetime TIMESTAMP DEFAULT CURRENT_TIMESTAMP()
);  


