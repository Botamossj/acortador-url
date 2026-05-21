package com.opp.redirect.rest;

import com.opp.redirect.dao.CodesDAO;
import com.opp.redirect.shorturl.Codificador;
import com.opp.redirect.shorturl.Decodificador;

import javax.ejb.EJB;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.net.URI;
import java.util.logging.Logger;

@Path("/L")
@Consumes(MediaType.WILDCARD)
@Produces("text/plain; charset=UTF-8")
public class ShortController {
    private static final Logger LOG = Logger.getLogger(ShortController.class.getName());

    @EJB
    private CodesDAO dao;


    static byte[] secret() {
        return Codificador.readSecretOrThrow();
    }

    static String fallbackUrl() {
        String v = System.getProperty("L_FALLBACK", System.getenv("L_FALLBACK"));
        return (v == null || v.isEmpty())
                ? "https://opp.cloudvolution.com.ec/Opportunity/"
                : v;
    }

    /* ------- Raíz: /L -> fallback ------- */
    @GET
    public Response root() {
        LOG.info("root /L -> fallback");
        return Response.seeOther(URI.create(fallbackUrl())).build();
    }

    
    /* ------- RESOLVER token y redirigir: /L/{token} ------- */
    @GET
    @Path("/{token: [0-9A-Za-z]+}")
    public Response go(@PathParam("token") String token) {
        try {
            long id64 = new Decodificador(secret()).verifyAndExtract(token);
            String target = dao.findUrlById(id64);
            if (target == null || target.trim().isEmpty()) {
              //  LOG.warning("go: id=" + id64 + " sin target/inactivo -> fallback");
                return Response.seeOther(URI.create(fallbackUrl())).build();
            }
            //LOG.info("go OK: token=" + token + " -> id=" + id64 + " -> " + target);
            return Response.seeOther(URI.create(target)).build();
        } catch (Exception e) {
            LOG.warning("go: token inválido/manipulado '" + token + "' -> fallback (" + e.getMessage() + ")");
            return Response.seeOther(URI.create(fallbackUrl())).build();
        }
    }
}






