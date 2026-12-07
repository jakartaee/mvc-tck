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
package ee.jakarta.tck.mvc.tests.mvc.controller.mediatype;

import jakarta.mvc.Controller;
import jakarta.mvc.View;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;

@Controller
@Path("mediatype")
public class MediaTypeController {

    @GET
    @Path("default")
    public String defaultMediaType() {
        return "view.jsp";
    }

    @GET
    @Path("view")
    @View("view.jsp")
    public void defaultMediaTypeOfView() {
    }

    @GET
    @Path("custom")
    @Produces("text/plain")
    public String customMediaType() {
        return "view.jsp";
    }

}

