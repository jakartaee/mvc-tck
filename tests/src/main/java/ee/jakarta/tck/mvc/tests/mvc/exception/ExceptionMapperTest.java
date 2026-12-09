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
package ee.jakarta.tck.mvc.tests.mvc.exception;

import org.htmlunit.HttpMethod;
import org.htmlunit.WebClient;
import org.htmlunit.WebRequest;
import org.htmlunit.WebResponse;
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

import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.startsWith;
import static org.hamcrest.MatcherAssert.assertThat;

@ExtendWith(ArquillianExtension.class)
@SpecVersion(spec = "mvc", version = "3.1")
public class ExceptionMapperTest {

    private static final String RENDERED_VIEW = "Error view: " + ExceptionMapperController.MESSAGE;

    @ArquillianResource
    private URL baseUrl;

    private WebClient webClient;

    @Deployment(testable = false)
    public static WebArchive createDeployment() {
        return Archives.getMvcArchive()
                .addClass(ExceptionMapperController.class)
                .addClass(ExceptionMapperException.class)
                .addClass(ExceptionMapperViewableMapper.class)
                .addView("Error view: ${message}", "exception/error.jsp")
                .build();
    }

    @BeforeEach
    public void before() {
        webClient = new WebClient();
        webClient.getOptions().setThrowExceptionOnFailingStatusCode(false);
        webClient.getOptions().setRedirectEnabled(false);
    }

    /**
     * The exception mapper renders a view, using the models it put into the request-scoped Models instance,
     * and the status code and headers of its response are preserved.
     */
    @Test
    @SpecAssertions({
            @SpecAssertion(section = Sections.MVC_EXCEPTION_MAPPERS, id = "exception-mapper-viewable"),
            @SpecAssertion(section = Sections.MVC_EXCEPTION_MAPPERS, id = "exception-mapper-status")
    })
    public void exceptionMapperRendersViewable() throws IOException {

        WebResponse response = request("text/html");

        assertThat(response.getStatusCode(), equalTo(ExceptionMapperViewableMapper.STATUS));
        assertThat(response.getResponseHeaderValue(ExceptionMapperViewableMapper.HEADER_NAME),
                equalTo(ExceptionMapperViewableMapper.HEADER_VALUE));
        assertThat(response.getContentAsString(), containsString(RENDERED_VIEW));

    }

    /**
     * The response of the exception mapper doesn't declare a media type, so text/html is used
     * even if the client accepts any media type.
     */
    @Test
    @SpecAssertions({
            @SpecAssertion(section = Sections.MVC_EXCEPTION_MAPPERS, id = "exception-mapper-viewable"),
            @SpecAssertion(section = Sections.MVC_EXCEPTION_MAPPERS, id = "exception-mapper-mediatype")
    })
    public void exceptionMapperDefaultsToTextHtml() throws IOException {

        WebResponse response = request("*/*");

        assertThat(response.getStatusCode(), equalTo(ExceptionMapperViewableMapper.STATUS));
        assertThat(response.getContentType(), equalTo("text/html"));
        assertThat(response.getContentAsString(), containsString(RENDERED_VIEW));

    }

    private WebResponse request(String accept) throws IOException {

        WebRequest request = new WebRequest(new URL(baseUrl.toString() + "mvc/exception"), HttpMethod.GET);
        request.setAdditionalHeader("Accept", accept);

        return webClient.loadWebResponse(request);

    }

}
