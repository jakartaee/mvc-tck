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
package ee.jakarta.tck.mvc.tests.mvc.controller.annotation;

import org.htmlunit.WebClient;
import org.htmlunit.WebResponse;
import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.arquillian.junit5.ArquillianExtension;
import org.jboss.arquillian.test.api.ArquillianResource;
import org.jboss.shrinkwrap.api.spec.WebArchive;
import org.jboss.test.audit.annotations.SpecAssertion;
import org.jboss.test.audit.annotations.SpecVersion;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import ee.jakarta.tck.mvc.Sections;
import ee.jakarta.tck.mvc.util.Archives;

import java.io.IOException;
import java.net.URL;

import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.MatcherAssert.assertThat;

@ExtendWith(ArquillianExtension.class)
@SpecVersion(spec = "mvc", version = "3.1")
public class ControllerAnnotationTest {

    @ArquillianResource
    private URL baseUrl;

    @Deployment(testable = false)
    public static WebArchive createDeployment() {
        return Archives.getMvcArchive()
                .addClass(MethodController.class)
                .addClass(ClassController.class)
                .addClass(HybridController.class)
                .addView("<h1>Rendered view #1</h1>", "view1.jsp")
                .addView("<h1>Rendered view #2</h1>", "view2.jsp")
                .build();
    }

    /**
     * An MVC controller is a JAX-RS resource method decorated by @Controller
     */
    @Test
    @SpecAssertion(section = Sections.MVC_CONTROLLERS, id = "ctrl-method")
    public void controllerMethod() throws IOException {

        // view rendered because method is a controller
        WebResponse response = new WebClient().getPage(baseUrl.toString() + "mvc/method/view1").getWebResponse();
        assertThat(response.getStatusCode(), equalTo(200));
        assertThat(response.getContentAsString(), containsString("Rendered view #1"));

    }

    /*
     * If this annotation is applied to a class, then all resource methods in it are regarded as controllers
     */
    @Test
    @SpecAssertion(section = Sections.MVC_CONTROLLERS, id = "ctrl-class")
    public void controllerClass() throws IOException {

        WebClient client = new WebClient();

        // view rendered because method is a controller
        WebResponse response1 = client.getPage(baseUrl.toString() + "mvc/class/view1").getWebResponse();
        assertThat(response1.getStatusCode(), equalTo(200));
        assertThat(response1.getContentAsString(), containsString("Rendered view #1"));

        // view rendered because method is a controller
        WebResponse response2 = client.getPage(baseUrl.toString() + "mvc/class/view2").getWebResponse();
        assertThat(response2.getStatusCode(), equalTo(200));
        assertThat(response2.getContentAsString(), containsString("Rendered view #2"));

    }


    /*
     * Using the @Controller annotation on a subset of methods defines a hybrid class in which certain
     * methods are controllers and others are traditional JAX-RS resource methods.
     */
    @Test
    @SpecAssertion(section = Sections.MVC_CONTROLLERS, id = "ctrl-hybrid")
    public void controllerHybrid() throws IOException {

        WebClient client = new WebClient();

        // view rendered because method is a controller
        WebResponse response1 = client.getPage(baseUrl.toString() + "mvc/hybrid/view1").getWebResponse();
        assertThat(response1.getStatusCode(), equalTo(200));
        assertThat(response1.getContentAsString(), containsString("Rendered view #1"));

        // view not rendered because method is not a controller
        WebResponse response2 = client.getPage(baseUrl.toString() + "mvc/hybrid/view2").getWebResponse();
        assertThat(response2.getStatusCode(), equalTo(200));
        assertThat(response2.getContentAsString(), containsString("view2.jsp"));

    }

}
