/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package persistence.database;

import org.junit.After;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import org.junit.Before;
import org.junit.Test;
import project.persistence.database.Session;
import project.common.enums.UserRole;

/**
 *
 * @author josem
 */
public class SessionTest {

    private Session session;

    @Before
    public void setUp() {
        session = Session.getInstance();
        session.closeSession();
    }

    @After
    public void tearDown() {
        session.closeSession();
    }

    @Test
    public void testSingletonInstance() {
        Session instance1 = Session.getInstance();
        Session instance2 = Session.getInstance();
        assertNotNull(instance1);
        assertSame(instance1, instance2);
    }

    @Test
    public void testStartSession() {
        session.startSession(UserRole.ALUMNO);
        assertTrue(session.isActive());
    }

    @Test
    public void testGetCurrentRole() {
        session.startSession(UserRole.TUTOR);
        assertEquals(UserRole.TUTOR, session.getCurrentRole());
    }

    @Test
    public void testIsActive() {
        assertFalse(session.isActive());
        session.startSession(UserRole.ALUMNO);
        assertTrue(session.isActive());
    }

    @Test
    public void testCloseSession() {
        session.startSession(UserRole.TUTOR_ADMINISTRADOR);
        session.closeSession();
        assertFalse(session.isActive());
        assertNull(session.getCurrentRole());
    }

    @Test
    public void testStartSessionAfterClose() {
        session.startSession(UserRole.TUTOR);
        session.closeSession();
        session.startSession(UserRole.ALUMNO);
        assertTrue(session.isActive());
        assertEquals(UserRole.ALUMNO, session.getCurrentRole());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNullRole() {
        session.startSession(null);
    }

    @Test
    public void testChangeSessionRole() {
        session.startSession(UserRole.ALUMNO);
        session.startSession(UserRole.TUTOR);
        assertEquals(UserRole.TUTOR, session.getCurrentRole());
    }
}
