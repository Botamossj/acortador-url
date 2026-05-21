package com.opp.redirect.dao;

import com.opp.redirect.entity.Codes;

import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

@Stateless
public class CodesDAO {

    @PersistenceContext(unitName = "redirectPU")
    private EntityManager em;

    public String findUrlById(long id) {
        Codes entity = em.find(Codes.class, id);
        if (entity == null) return null;
        String url = entity.getUrl();
        return (url != null && !url.trim().isEmpty()) ? url : null;
    }
}
