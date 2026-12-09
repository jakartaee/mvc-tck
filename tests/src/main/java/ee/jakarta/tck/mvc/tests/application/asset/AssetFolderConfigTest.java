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
package ee.jakarta.tck.mvc.tests.application.asset;

import ee.jakarta.tck.mvc.Sections;
import ee.jakarta.tck.mvc.util.Archives;
import org.htmlunit.WebClient;
import org.htmlunit.WebRequest;
import org.htmlunit.WebResponse;
import org.htmlunit.html.HtmlPage;
import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.arquillian.junit5.ArquillianExtension;
import org.jboss.arquillian.test.api.ArquillianResource;
import org.jboss.shrinkwrap.api.asset.StringAsset;
import org.jboss.shrinkwrap.api.spec.WebArchive;
import org.jboss.test.audit.annotations.SpecAssertion;
import org.jboss.test.audit.annotations.SpecVersion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.IOException;
import java.net.URL;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Static assets are served from the asset folder configured with {@code MvcContext.ASSET_FOLDER}.
 */
@ExtendWith(ArquillianExtension.class)
@SpecVersion(spec = "mvc", version = "3.1")
public class AssetFolderConfigTest {

    @ArquillianResource
    private URL baseUrl;

    private WebClient webClient;

    @Deployment(testable = false)
    public static WebArchive createDeployment() {
        return Archives.getMvcArchive(AssetFolderApplication.class)
                .addClass(AssetController.class)
                .addView("asset/links.jsp")
                .build()
                .addAsWebInfResource(new StringAsset(AssetTest.STYLE), "custom-assets/css/style.css")
                .addAsWebInfResource(new StringAsset(AssetTest.SECRET), "assets/css/missing.css");
    }

    @BeforeEach
    public void before() {
        webClient = new WebClient();
        webClient.getOptions().setThrowExceptionOnFailingStatusCode(false);
        webClient.getOptions().setRedirectEnabled(false);
    }

    /**
     * An asset in the configured asset folder is served at its URI.
     */
    @Test
    @SpecAssertion(section = Sections.APPLICATION_STATIC_ASSETS, id = "asset-folder")
    public void configuredAssetFolderIsUsed() throws IOException {

        WebResponse response = get(AssetTest.href(links(), "style"));

        assertThat(response.getStatusCode(), equalTo(200));
        assertThat(response.getContentAsString(), equalTo(AssetTest.STYLE));

    }

    /**
     * Assets in the default asset folder are not served if another asset folder is configured.
     */
    @Test
    @SpecAssertion(section = Sections.APPLICATION_STATIC_ASSETS, id = "asset-folder")
    public void defaultAssetFolderIsNotUsed() throws IOException {

        assertThat(get(AssetTest.href(links(), "missing")).getStatusCode(), equalTo(404));

    }

    private HtmlPage links() throws IOException {
        return webClient.getPage(baseUrl.toString() + "mvc/asset");
    }

    private WebResponse get(String href) throws IOException {
        return webClient.loadWebResponse(new WebRequest(new URL(baseUrl, href)));
    }

}
