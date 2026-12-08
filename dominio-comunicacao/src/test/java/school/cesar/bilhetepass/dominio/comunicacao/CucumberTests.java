package school.cesar.bilhetepass.dominio.comunicacao;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectDirectories;
import org.junit.platform.suite.api.Suite;

import io.cucumber.junit.platform.engine.Constants;

@Suite
@IncludeEngines("cucumber")
@ConfigurationParameter(key = Constants.GLUE_PROPERTY_NAME, value = "school.cesar.bilhetepass.dominio.comunicacao")
@SelectDirectories("src/test/resources")
public class CucumberTests {
}
