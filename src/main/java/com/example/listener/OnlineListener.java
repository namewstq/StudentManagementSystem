package com.example.listener;

import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;

public class OnlineListener implements HttpSessionListener {
    
    @Override
    public void sessionCreated(HttpSessionEvent se) {
        ServletContext context = se.getSession().getServletContext();
        synchronized (context) {
            Integer online = (Integer) context.getAttribute("online");
            if (online == null) {
                online = -1;
            }
            context.setAttribute("online", online + 1);
            System.out.println("Session created, online count: " + (online + 1));
        }
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent se) {
        ServletContext context = se.getSession().getServletContext();
        synchronized (context) {
            Integer online = (Integer) context.getAttribute("online");
            if (online == null) {
                online = 0;
            }
            if (online > 0) {
                context.setAttribute("online", online - 1);
                System.out.println("Session destroyed, online count: " + (online - 1));
            } else {
                context.setAttribute("online", 0);
                System.out.println("Session destroyed, online count reset to 0");
            }
        }
    }
}