package com.qa.architecture.runners;

import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

/**
 * Modern Cucumber-JVM 8 test suite runner powered by JUnit Platform Suite.
 *
 * <p>Glue packages, report plugins, and sequential vs. parallel settings live in
 * {@code src/test/resources/junit-platform.properties} and can be overridden from Maven CLI:
 * <ul>
 *   <li>Single/sequential: {@code .\mvnw.cmd test}</li>
 *   <li>Parallel: {@code .\mvnw.cmd test -Pparallel -Dthreads=3}</li>
 *   <li>By tag: {@code .\mvnw.cmd test -Dcucumber.filter.tags="@smoke"}</li>
 * </ul>
 */
@Suite
@IncludeEngines("cucumber")
@SelectPackages("features")
public class RunCucumberTest {
}
