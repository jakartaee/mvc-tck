/*
 * Copyright © 2018 Christian Kaltepoth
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
package ee.jakarta.tck.mvc.tests.mvc.controller.returntype;

import org.htmlunit.Page;
import org.htmlunit.WebClient;
import org.htmlunit.WebResponse;
import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.arquillian.junit5.ArquillianExtension;
import org.jboss.arquillian.test.api.ArquillianResource;
import org.jboss.shrinkwrap.api.spec.WebArchive;
import org.jboss.test.audit.annotations.SpecAssertion;
import org.jboss.test.audit.annotations.SpecAssertions;
import org.jboss.test.audit.annotations.SpecVersion;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import ee.jakarta.tck.mvc.Sections;
import ee.jakarta.tck.mvc.util.Archives;

import java.io.IOException;
import java.net.URL;

import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.MatcherAssert.assertThat;

@ExtendWith(ArquillianExtension.class)
@SpecVersion(spec = "mvc", version = "3.1")
public class ReturnTypeTest {

    @ArquillianResource
    private URL baseUrl;

    @Deployment(testable = false)
    public static WebArchive createDeployment() {
        return Archives.getMvcArchive()
                .addClass(ReturnTypesController.class)
                .addView("Some rendered view", "view.jsp")
                .build();
    }

    /**
     * - In particular, a return type of String is interpreted as a view path rather than text content
     * - A string returned is interpreted as a view path
     */
    @Test
    @SpecAssertions({
            @SpecAssertion(section = Sections.MVC_CONTROLLERS, id = "return-string"),
            @SpecAssertion(section = Sections.MVC_CONTROLLERS, id = "return-string2"),
    })
    public void stringReturnType() throws IOException {

        WebResponse response = new WebClient()
                .getPage(baseUrl.toString() + "mvc/return/string")
                .getWebResponse();

        // string result just renders the corresponding view
        assertThat(response.getStatusCode(), equalTo(200));
        assertThat(response.getContentAsString(), containsString("Some rendered view"));

    }

    /**
     * A controller method that returns void is REQUIRED to be decorated by @View
     */
    @Test
    @SpecAssertion(section = Sections.MVC_CONTROLLERS, id = "return-void")
    public void voidWithViewAnnotation() throws IOException {

        WebResponse response = new WebClient()
                .getPage(baseUrl.toString() + "mvc/return/void-with-view")
                .getWebResponse();

        // void with @View renders the view referenced in the annotation
        assertThat(response.getStatusCode(), equalTo(200));
        assertThat(response.getContentAsString(), containsString("Some rendered view"));

    }

    /**
     * A controller method that returns void is REQUIRED to be decorated by @View
     */
    @Test
    @SpecAssertion(section = Sections.MVC_CONTROLLERS, id = "return-void")
    public void voidWithoutViewAnnotation() throws IOException {

        // prepare client not fail for 500 status code
        WebClient client = new WebClient();
        client.getOptions().setThrowExceptionOnFailingStatusCode(false);

        // void without @View must not work
        Page page = client.getPage(baseUrl.toString() + "mvc/return/void-no-view");
        assertThat("Expected status code != 204", page, notNullValue());
        assertThat(page.getWebResponse().getStatusCode(), equalTo(500));

    }

    /**
     * A Viewable returned is interpreted as a view
     */
    @Test
    @SpecAssertion(section = Sections.MVC_CONTROLLERS, id = "return-viewable")
    public void viewableReturnType() throws IOException {

        WebResponse response = new WebClient()
                .getPage(baseUrl.toString() + "mvc/return/viewable")
                .getWebResponse();

        // a Viewable renders the view it describes
        assertThat(response.getStatusCode(), equalTo(200));
        assertThat(response.getContentAsString(), containsString("Some rendered view"));

    }

    /**
     * A JAX-RS Response whose entity's type is one of the above
     */
    @Test
    @SpecAssertions({
            @SpecAssertion(section = Sections.MVC_CONTROLLERS, id = "return-response"),
            @SpecAssertion(section = Sections.MVC_CONTROLLERS, id = "return-viewable")
    })
    public void responseWithViewableEntity() throws IOException {

        WebResponse response = new WebClient()
                .getPage(baseUrl.toString() + "mvc/return/response-viewable")
                .getWebResponse();

        // Viewable entity
        assertThat(response.getStatusCode(), equalTo(200));
        assertThat(response.getContentAsString(), containsString("Some rendered view"));

    }

    /**
     * A JAX-RS Response whose entity's type is one of the above
     */
    @Test
    @SpecAssertion(section = Sections.MVC_CONTROLLERS, id = "return-response")
    public void responseWithStringEntity() throws IOException {

        WebResponse response = new WebClient()
                .getPage(baseUrl.toString() + "mvc/return/response-string")
                .getWebResponse();

        // string entity
        assertThat(response.getStatusCode(), equalTo(200));
        assertThat(response.getContentAsString(), containsString("Some rendered view"));

    }

    /**
     * A JAX-RS Response whose entity's type is one of the above
     */
    @Test
    @SpecAssertion(section = Sections.MVC_CONTROLLERS, id = "return-response")
    public void responseWithNullEntity() throws IOException {

        WebResponse response = new WebClient()
                .getPage(baseUrl.toString() + "mvc/return/response-null")
                .getWebResponse();

        // null entity
        assertThat(response.getStatusCode(), equalTo(200));
        assertThat(response.getContentAsString(), containsString("Some rendered view"));

    }


    /**
     * The default view MUST be used only when such a non-void controller method returns a null value
     */
    @Test
    @SpecAssertion(section = Sections.MVC_CONTROLLERS, id = "non-null-viewable")
    public void stringWithNullResult() throws IOException {

        WebResponse response = new WebClient()
                .getPage(baseUrl.toString() + "mvc/return/string-null")
                .getWebResponse();

        // return null from string method uses @View
        assertThat(response.getStatusCode(), equalTo(200));
        assertThat(response.getContentAsString(), containsString("Some rendered view"));

    }

}
