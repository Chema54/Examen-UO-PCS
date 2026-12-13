/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package common.enumstest;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import org.junit.Test;
import project.common.enums.UserRole;

/**
 *
 * @author josem
 */
public class UserRoleTest {
    

    @Test
    public void testAllRoles() {
        UserRole[] roles = UserRole.values();

        assertEquals(3, roles.length);
        assertArrayEquals(
            new UserRole[]{
                UserRole.ALUMNO,
                UserRole.TUTOR,
                UserRole.TUTOR_ADMINISTRADOR
            },
            roles
        );
    }

    @Test
    public void testAlumnoRole() {
        assertEquals(UserRole.ALUMNO, UserRole.valueOf("ALUMNO"));
    }

    @Test
    public void testTutorRole() {
        assertEquals(UserRole.TUTOR, UserRole.valueOf("TUTOR"));
    }

    @Test
    public void testTutorAdministradorRole() {
        assertEquals(UserRole.TUTOR_ADMINISTRADOR, UserRole.valueOf("TUTOR_ADMINISTRADOR"));
    }

    @Test
    public void testLowercaseConversion() {
        assertEquals("alumno", UserRole.ALUMNO.toString().toLowerCase());
        assertEquals("tutor", UserRole.TUTOR.toString().toLowerCase());
        assertEquals("tutor_administrador", UserRole.TUTOR_ADMINISTRADOR.toString().toLowerCase());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidRole() {
        UserRole.valueOf("ADMINISTRADOR");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEmptyRole() {
        UserRole.valueOf("");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testRoleWithDifferentCase() {
        UserRole.valueOf("alumno");
    }

    @Test(expected = NullPointerException.class)
    public void testNullRole() {
        UserRole.valueOf(null);
    }
    
}
