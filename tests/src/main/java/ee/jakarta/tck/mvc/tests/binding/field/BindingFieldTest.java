/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v. 2.0, which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the
 * Eclipse Public License v. 2.0 are satisfied: GNU General Public License,
 * version 2 with the GNU Classpath Exception, which is available at
 * https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 */
package ee.jakarta.tck.mvc.tests.binding.field;

import org.htmlunit.HttpMethod;
import org.htmlunit.WebClient;
import org.htmlunit.WebRequest;
import org.htmlunit.html.HtmlPage;
import org.htmlunit.util.NameValuePair;
import ee.jakarta.tck.mvc.Sections;
import ee.jakarta.tck.mvc.util.Archives;
import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.arquillian.junit5.ArquillianExtension;
import org.jboss.arquillian.test.api.ArquillianResource;
import org.jboss.shrinkwrap.api.spec.WebArchive;
import org.jboss.test.audit.annotations.SpecAssertion;
import org.jboss.test.audit.annotations.SpecAssertions;
import org.jboss.test.audit.annotations.SpecVersion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.IOException;
import java.net.URL;
import java.util.Arrays;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Jakarta MVC binding rules apply to controller fields annotated with <code>@MvcBinding</code>,
 * whether they are declared in the controller class or in a superclass.
 */
@ExtendWith(ArquillianExtension.class)
@SpecVersion(spec = "mvc", version = "3.1")
public class BindingFieldTest {

    @ArquillianResource
    private URL baseUrl;

    private WebClient webClient;

    @Deployment(testable = false)
    public static WebArchive createDeployment() {
        return Archives.getMvcArchive()
                .addClass(BindingFieldController.class)
                .addClass(BindingFieldBaseController.class)
                .addClass(BindingFieldInheritedController.class)
                .addClass(BindingFieldResult.class)
                .addView("binding/field/result.jsp")
                .build();
    }

    @BeforeEach
    public void before() {
        webClient = new WebClient();
        webClient.getOptions().setThrowExceptionOnFailingStatusCode(false);
        webClient.getOptions().setRedirectEnabled(false);
    }

    @Test
    @SpecAssertions({
            @SpecAssertion(section = Sections.BINDING_ANNOTATION, id = "mvc-binding"),
            @SpecAssertion(section = Sections.BINDING_ERROR_HANDLING, id = "invoke-controller")
    })
    public void declaredFieldIsBound() throws IOException {
        assertValid(submit("declared", "20", "Duke"));
    }

    @Test
    @SpecAssertions({
            @SpecAssertion(section = Sections.BINDING_ANNOTATION, id = "mvc-binding"),
            @SpecAssertion(section = Sections.BINDING_ERROR_HANDLING, id = "invoke-controller")
    })
    public void declaredFieldValidationError() throws IOException {
        assertAgeError(submit("declared", "12", "Duke"));
    }

    @Test
    @SpecAssertions({
            @SpecAssertion(section = Sections.BINDING_ANNOTATION, id = "mvc-binding"),
            @SpecAssertion(section = Sections.BINDING_ERROR_HANDLING, id = "invoke-controller")
    })
    public void declaredFieldBindingError() throws IOException {
        assertAgeError(submit("declared", "foobar", "Duke"));
    }

    @Test
    @SpecAssertions({
            @SpecAssertion(section = Sections.BINDING_ANNOTATION, id = "mvc-binding-inherited"),
            @SpecAssertion(section = Sections.BINDING_ERROR_HANDLING, id = "invoke-controller")
    })
    public void inheritedFieldIsBound() throws IOException {
        assertValid(submit("inherited", "20", "Duke"));
    }

    @Test
    @SpecAssertions({
            @SpecAssertion(section = Sections.BINDING_ANNOTATION, id = "mvc-binding-inherited"),
            @SpecAssertion(section = Sections.BINDING_ERROR_HANDLING, id = "invoke-controller")
    })
    public void inheritedFieldValidationError() throws IOException {
        assertAgeError(submit("inherited", "12", "Duke"));
    }

    @Test
    @SpecAssertions({
            @SpecAssertion(section = Sections.BINDING_ANNOTATION, id = "mvc-binding-inherited"),
            @SpecAssertion(section = Sections.BINDING_ERROR_HANDLING, id = "invoke-controller")
    })
    public void inheritedFieldBindingError() throws IOException {
        assertAgeError(submit("inherited", "foobar", "Duke"));
    }

    private static void assertValid(HtmlPage page) {
        assertThat(page.getWebResponse().getStatusCode(), equalTo(200));
        assertThat(value(page, "allErrors"), equalTo("0"));
        assertThat(value(page, "age"), equalTo("20"));
        assertThat(value(page, "name"), equalTo("Duke"));
    }

    /*
     * The controller is invoked despite the invalid value, and the error is reported
     * for that field only.
     */
    private static void assertAgeError(HtmlPage page) {
        assertThat(page.getWebResponse().getStatusCode(), equalTo(200));
        assertThat(value(page, "allErrors"), equalTo("1"));
        assertThat(value(page, "ageErrors"), equalTo("1"));
        assertThat(value(page, "nameErrors"), equalTo("0"));
        assertThat(value(page, "name"), equalTo("Duke"));
    }

    private HtmlPage submit(String path, String age, String name) throws IOException {

        WebRequest request = new WebRequest(new URL(baseUrl.toString() + "mvc/binding/field/" + path),
                HttpMethod.POST);
        request.setRequestParameters(Arrays.asList(
                new NameValuePair("age", age),
                new NameValuePair("name", name)
        ));

        return webClient.getPage(request);

    }

    private static String value(HtmlPage page, String id) {
        return page.getElementById(id).getTextContent().trim();
    }

}
