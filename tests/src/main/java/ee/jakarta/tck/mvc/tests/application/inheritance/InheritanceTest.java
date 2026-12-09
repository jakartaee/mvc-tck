/*
 * Copyright (c) 2019 Christian Kaltepoth
 * Copyright (c) 2019, 2025 Contributors to the Eclipse Foundation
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
package ee.jakarta.tck.mvc.tests.application.inheritance;

import org.htmlunit.Page;
import org.htmlunit.WebClient;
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
import ee.jakarta.tck.mvc.Sections;
import ee.jakarta.tck.mvc.util.Archives;

import java.io.IOException;
import java.net.URL;

import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.MatcherAssert.assertThat;

@ExtendWith(ArquillianExtension.class)
@SpecVersion(spec = "mvc", version = "3.1")
public class InheritanceTest {

    @ArquillianResource
    private URL baseUrl;

    private WebClient webClient;

    @Deployment(testable = false)
    public static WebArchive createDeployment() {
        return Archives.getMvcArchive()
                .addClass(InheritanceController.class)
                .addClass(InheritanceBaseClass.class)
                .addClass(InheritanceBaseInterface.class)
                .addView("application/inheritance/controller.jsp")
                .addView("application/inheritance/superclass.jsp")
                .addView("application/inheritance/interface.jsp")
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
            @SpecAssertion(section = Sections.APPLICATION_INHERITANCE, id = "inheritance")
    })
    public void annotationsOnlyOnControllerMethod() throws IOException {

        Page page = webClient.getPage(baseUrl.toString() +
                "mvc/application/inheritance/annotations-only-on-controller-method"
        );

        assertThat(page.getWebResponse().getStatusCode(), equalTo(200));
        assertThat(
                page.getWebResponse().getContentAsString(),
                containsString("Annotations on controller win!")
        );

    }

    @Test
    @SpecAssertions({
            @SpecAssertion(section = Sections.APPLICATION_INHERITANCE, id = "inheritance")
    })
    public void annotationsOnlyOnSuperMethod() throws IOException {

        Page page = webClient.getPage(baseUrl.toString() +
                "mvc/application/inheritance/annotations-only-on-super-method"
        );

        assertThat(page.getWebResponse().getStatusCode(), equalTo(200));
        assertThat(
                page.getWebResponse().getContentAsString(),
                containsString("Annotations on superclass win!")
        );

    }

    @Test
    @SpecAssertions({
            @SpecAssertion(section = Sections.APPLICATION_INHERITANCE, id = "inheritance")
    })
    public void annotationsOnControllerAndSuperMethod() throws IOException {

        Page page = webClient.getPage(baseUrl.toString() +
                "mvc/application/inheritance/annotations-on-controller-and-super-method"
        );

        assertThat(page.getWebResponse().getStatusCode(), equalTo(200));
        assertThat(
                page.getWebResponse().getContentAsString(),
                containsString("Annotations on controller win!")
        );

    }

    @Test
    @SpecAssertions({
            @SpecAssertion(section = Sections.APPLICATION_INHERITANCE, id = "inheritance")
    })
    public void annotationsOnlyOnInterfaceMethod() throws IOException {

        Page page = webClient.getPage(baseUrl.toString() +
                "mvc/application/inheritance/annotations-only-on-interface-method"
        );

        assertThat(page.getWebResponse().getStatusCode(), equalTo(200));
        assertThat(
                page.getWebResponse().getContentAsString(),
                containsString("Annotations on interface win!")
        );

    }

    @Test
    @SpecAssertions({
            @SpecAssertion(section = Sections.APPLICATION_INHERITANCE, id = "inheritance")
    })
    public void annotationsOnControllerAndInterfaceMethod() throws IOException {

        Page page = webClient.getPage(baseUrl.toString() +
                "mvc/application/inheritance/annotations-on-controller-and-interface-method"
        );

        assertThat(page.getWebResponse().getStatusCode(), equalTo(200));
        assertThat(
                page.getWebResponse().getContentAsString(),
                containsString("Annotations on controller win!")
        );

    }

    @Test
    @SpecAssertions({
            @SpecAssertion(section = Sections.APPLICATION_INHERITANCE, id = "inheritance"),
            @SpecAssertion(section = Sections.APPLICATION_INHERITANCE, id = "class-vs-iface")
    })
    public void annotationsOnSuperClassAndInterfaceMethod() throws IOException {

        Page page = webClient.getPage(baseUrl.toString() +
                "mvc/application/inheritance/annotations-on-superclass-and-interface-method"
        );

        assertThat(page.getWebResponse().getStatusCode(), equalTo(200));
        assertThat(
                page.getWebResponse().getContentAsString(),
                containsString("Annotations on superclass win!")
        );

    }

}
