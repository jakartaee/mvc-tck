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
package ee.jakarta.tck.mvc.tests.binding.haserrors;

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

@ExtendWith(ArquillianExtension.class)
@SpecVersion(spec = "mvc", version = "3.1")
public class BindingHasErrorsTest {

    @ArquillianResource
    private URL baseUrl;

    private WebClient webClient;

    @Deployment(testable = false)
    public static WebArchive createDeployment() {
        return Archives.getMvcArchive()
                .addClass(BindingHasErrorsController.class)
                .addClass(BindingHasErrorsForm.class)
                .addView("binding/haserrors/result.jsp")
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
            @SpecAssertion(section = Sections.BINDING_ERROR_HANDLING, id = "binding-result-has-errors"),
            @SpecAssertion(section = Sections.BINDING_ERROR_HANDLING, id = "binding-result-has-errors-param")
    })
    public void noErrors() throws IOException {

        HtmlPage page = submit("20");

        assertThat(page.getWebResponse().getStatusCode(), equalTo(200));
        assertThat(value(page, "isFailed"), equalTo("false"));
        assertThat(value(page, "hasErrors"), equalTo("false"));
        assertThat(value(page, "ageGetErrorsEmpty"), equalTo("true"));
        assertThat(value(page, "ageHasErrors"), equalTo("false"));
        assertThat(value(page, "nameGetErrorsEmpty"), equalTo("true"));
        assertThat(value(page, "nameHasErrors"), equalTo("false"));
        assertThat(value(page, "unknownHasErrors"), equalTo("false"));

    }

    @Test
    @SpecAssertions({
            @SpecAssertion(section = Sections.BINDING_ERROR_HANDLING, id = "binding-result-has-errors"),
            @SpecAssertion(section = Sections.BINDING_ERROR_HANDLING, id = "binding-result-has-errors-param")
    })
    public void validationError() throws IOException {

        HtmlPage page = submit("12");

        assertThat(page.getWebResponse().getStatusCode(), equalTo(200));
        assertThat(value(page, "isFailed"), equalTo("true"));
        assertThat(value(page, "hasErrors"), equalTo("true"));
        assertThat(value(page, "ageGetErrorsEmpty"), equalTo("false"));
        assertThat(value(page, "ageHasErrors"), equalTo("true"));
        assertThat(value(page, "nameGetErrorsEmpty"), equalTo("true"));
        assertThat(value(page, "nameHasErrors"), equalTo("false"));
        assertThat(value(page, "unknownHasErrors"), equalTo("false"));

    }

    @Test
    @SpecAssertions({
            @SpecAssertion(section = Sections.BINDING_ERROR_HANDLING, id = "binding-result-has-errors"),
            @SpecAssertion(section = Sections.BINDING_ERROR_HANDLING, id = "binding-result-has-errors-param")
    })
    public void bindingError() throws IOException {

        HtmlPage page = submit("foobar");

        assertThat(page.getWebResponse().getStatusCode(), equalTo(200));
        assertThat(value(page, "isFailed"), equalTo("true"));
        assertThat(value(page, "hasErrors"), equalTo("true"));
        assertThat(value(page, "ageGetErrorsEmpty"), equalTo("false"));
        assertThat(value(page, "ageHasErrors"), equalTo("true"));
        assertThat(value(page, "nameGetErrorsEmpty"), equalTo("true"));
        assertThat(value(page, "nameHasErrors"), equalTo("false"));
        assertThat(value(page, "unknownHasErrors"), equalTo("false"));

    }

    @Test
    @SpecAssertion(section = Sections.BINDING_ERROR_HANDLING, id = "binding-result-has-errors-param")
    public void hasErrorsInView() throws IOException {

        HtmlPage page = submit("12");

        assertThat(page.getWebResponse().getStatusCode(), equalTo(200));
        assertThat(value(page, "viewAgeHasErrors"), equalTo("true"));
        assertThat(value(page, "viewNameHasErrors"), equalTo("false"));

    }

    @Test
    @SpecAssertion(section = Sections.BINDING_ERROR_HANDLING, id = "binding-result-null-param")
    public void nullParamThrowsNullPointerException() throws IOException {

        HtmlPage page = submit("12");

        assertThat(page.getWebResponse().getStatusCode(), equalTo(200));
        assertThat(value(page, "getErrorsNull"), equalTo(NullPointerException.class.getName()));
        assertThat(value(page, "hasErrorsNull"), equalTo(NullPointerException.class.getName()));

    }

    private HtmlPage submit(String age) throws IOException {

        WebRequest request = new WebRequest(new URL(baseUrl.toString() + "mvc/binding/has-errors"), HttpMethod.POST);
        request.setRequestParameters(Arrays.asList(
                new NameValuePair("age", age),
                new NameValuePair("name", "Duke")
        ));

        return webClient.getPage(request);

    }

    private static String value(HtmlPage page, String id) {
        return page.getElementById(id).getTextContent().trim();
    }

}
