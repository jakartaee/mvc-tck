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
package ee.jakarta.tck.mvc.tests.mvc.redirect.send;

import org.htmlunit.WebClient;
import org.htmlunit.WebResponse;
import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.arquillian.junit5.ArquillianExtension;
import org.jboss.arquillian.test.api.ArquillianResource;
import org.jboss.shrinkwrap.api.spec.WebArchive;
import org.jboss.test.audit.annotations.SpecAssertion;
import org.jboss.test.audit.annotations.SpecVersion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import ee.jakarta.tck.mvc.Sections;
import ee.jakarta.tck.mvc.util.Archives;

import java.io.IOException;
import java.net.URL;

import static org.hamcrest.CoreMatchers.anyOf;
import static org.hamcrest.CoreMatchers.endsWith;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.MatcherAssert.assertThat;
import static ee.jakarta.tck.mvc.util.MvcMatchers.isRedirectStatus;

@ExtendWith(ArquillianExtension.class)
@SpecVersion(spec = "mvc", version = "3.1")
public class SendRedirectTest {

    @ArquillianResource
    private URL baseUrl;

    private WebClient webClient;

    @Deployment(testable = false)
    public static WebArchive createDeployment() {
        return Archives.getMvcArchive()
                .addClass(SendRedirectController.class)
                .addView("Redirect target", "target.jsp")
                .build();
    }

    @BeforeEach
    public void setUp() throws Exception {
        webClient = new WebClient();
        webClient.getOptions().setRedirectEnabled(false);
        webClient.getOptions().setThrowExceptionOnFailingStatusCode(false);
    }

    /**
     * Controllers can redirect using a JAX-RS Response object
     */
    @Test
    @SpecAssertion(section = Sections.MVC_REDIRECT, id = "redirect-response")
    public void redirectViaResponse() throws IOException {

        WebResponse response = webClient
                .getPage(baseUrl.toString() + "mvc/send-redirect/response")
                .getWebResponse();

        assertThat(response.getStatusCode(), isRedirectStatus());
        assertThat(response.getResponseHeaderValue("Location"), endsWith("/target"));

    }

    /**
     * Controllers can redirect using the "redirect:" prefix
     */
    @Test
    @SpecAssertion(section = Sections.MVC_REDIRECT, id = "redirect-prefix")
    public void redirectViaRedirectPrefix() throws IOException {

        WebResponse response = webClient
                .getPage(baseUrl.toString() + "mvc/send-redirect/prefix")
                .getWebResponse();

        assertThat(response.getStatusCode(), isRedirectStatus());
        assertThat(response.getResponseHeaderValue("Location"), endsWith("/target"));

    }

    /**
     * Path should be relative using response
     */
    @Test
    @SpecAssertion(section = Sections.MVC_REDIRECT, id = "redirect-relative")
    public void relativePathResponse() throws IOException {

        WebResponse response = webClient
                .getPage(baseUrl.toString() + "mvc/send-redirect/response")
                .getWebResponse();

        assertThat(response.getStatusCode(), isRedirectStatus());
        assertThat(
                response.getResponseHeaderValue("Location"),
                equalTo(baseUrl + "mvc/send-redirect/target")
        );

    }

    /**
     * Path should be relative using prefix
     */
    @Test
    @SpecAssertion(section = Sections.MVC_REDIRECT, id = "redirect-relative")
    public void relativePathRedirectPrefix() throws IOException {

        WebResponse response = webClient
                .getPage(baseUrl.toString() + "mvc/send-redirect/prefix")
                .getWebResponse();

        assertThat(response.getStatusCode(), isRedirectStatus());
        assertThat(
                response.getResponseHeaderValue("Location"),
                equalTo(baseUrl + "mvc/send-redirect/target")
        );

    }

    /**
     * Redirect must use 303 or 302 status code
     */
    @Test
    @SpecAssertion(section = Sections.MVC_REDIRECT, id = "redirect-303-302")
    public void usesCorrectStatusCide() throws IOException {

        WebResponse response = webClient
                .getPage(baseUrl.toString() + "mvc/send-redirect/prefix")
                .getWebResponse();

        assertThat(response.getStatusCode(), anyOf(equalTo(303), equalTo(302)));
        assertThat(response.getResponseHeaderValue("Location"), endsWith("/target"));

    }

}
