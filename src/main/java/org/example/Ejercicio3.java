package org.example;
import java.sql.*;
import java.util.*;

public class Ejercicio3 {
    /*
    En este ejercicio definiremos tres métodos y luego los llamaremos en el main.
    El primer method contiene la consulta para ver la clasificación por ciclistas, el segundo la de equipos
    y el tercero las etapas.
    El main es una mezcla de do-while con un switch para el menú interactivo.
     */


    /*
    Este méthod contiene una consulta con un gran SELECT con una función de SUM(puntos) que requiere un group by ciclista,
    un JOIN con las tablas ciclista, participación y equipo y un FETCH FIRST 10 ROWS ONLY.
    También contiene el try with resources necesario y el procesamiento del result set. Este method no requiere parámetros de entrada del usuario.
     */
    static void clasificacionCiclistas(Connection conn) throws SQLException {
        String sql1 = "SELECT C.NOMBRE, E.NOMBRE, SUM(P.PUNTOS) AS PUNTOS_TOTALES " +
                "FROM CICLISTA C " +
                "JOIN PARTICIPACION P ON C.ID_CICLISTA = P.ID_CICLISTA " +
                "JOIN EQUIPO E ON C.ID_EQUIPO = E.ID_EQUIPO " +
                "GROUP BY C.ID_CICLISTA, C.NOMBRE, E.NOMBRE " +
                "ORDER BY PUNTOS_TOTALES DESC " +
                "FETCH FIRST 10 ROWS ONLY";

        try (PreparedStatement ps = conn.prepareStatement(sql1);
             ResultSet rs = ps.executeQuery()) {
            System.out.println("--- TOP 10 CICLISTAS POR PUNTOS ---");
            while (rs.next()) {
                System.out.println(rs.getString(1) + " - " + rs.getString(2) + " - " + rs.getInt(3));
            }
        }
    }

    /*
    Este es parecido al anterior pero la lógica de agrupación de la consulta es por equipos.
     */
    static void clasificacionEquipos(Connection conn) throws SQLException {
        String sql2 = "SELECT E.NOMBRE, E.PAIS, SUM(P.PUNTOS) AS PUNTOS_EQUIPO " +
                "FROM EQUIPO E " +
                "JOIN CICLISTA C ON E.ID_EQUIPO = C.ID_EQUIPO " +
                "JOIN PARTICIPACION P ON C.ID_CICLISTA = P.ID_CICLISTA " +
                "GROUP BY E.ID_EQUIPO, E.NOMBRE, E.PAIS " +
                "ORDER BY PUNTOS_EQUIPO DESC";

        try (PreparedStatement ps = conn.prepareStatement(sql2);
             ResultSet rs = ps.executeQuery()) {
            System.out.println("--- CLASIFICACIÓN POR EQUIPOS ---");
            while (rs.next()) {
                System.out.println(rs.getString(1) + " - " + rs.getString(2) + " - " + rs.getInt(3));
            }
        }
    }

    static void rankingEtapas(Connection conn) throws SQLException {
        /*
        Este contiene dos consultas, la primera una SELECT completa de la tabla etapa ETAPA y la segunda
        es una consulta con subconsulta where distancia > (SELECT AVG(distancia))
         */
        String sql3 = "SELECT NUMERO, ORIGEN, DESTINO, DISTANCIA_KM, FECHA " +
                "FROM ETAPA " +
                "ORDER BY DISTANCIA_KM DESC " +
                "FETCH FIRST 3 ROWS ONLY";

        try (PreparedStatement ps = conn.prepareStatement(sql3);
             ResultSet rs = ps.executeQuery()) {
            System.out.println("--- TOP 3 ETAPAS MÁS LARGAS ---");
            while (rs.next()) {
                System.out.println(rs.getInt(1) + " - " + rs.getString(2) + " - " +
                        rs.getString(3) + " - " + rs.getInt(4) + " km - " + rs.getDate(5));
            }
        }

        //etapas por encima de la media
        String sql3b = "SELECT NUMERO, ORIGEN, DESTINO, DISTANCIA_KM, FECHA " +
                "FROM ETAPA " +
                "WHERE DISTANCIA_KM > (SELECT AVG(DISTANCIA_KM) FROM ETAPA) " +
                "ORDER BY DISTANCIA_KM DESC";

        try (PreparedStatement ps = conn.prepareStatement(sql3b);
             ResultSet rs = ps.executeQuery()) {
            System.out.println("--- ETAPAS POR ENCIMA DE LA MEDIA ---");
            while (rs.next()) {
                System.out.println(rs.getInt(1) + " - " + rs.getString(2) + " - " +
                        rs.getString(3) + " - " + rs.getInt(4) + " km - " + rs.getDate(5));
            }
        }
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        try (Connection conn = Conexion.getConnection()) {

            int opcion;
            do {
                System.out.println("\n--- MENÚ ---");
                System.out.println("1. Clasificación general por puntos");
                System.out.println("2. Clasificación por equipos");
                System.out.println("3. Ranking de etapas largas");
                System.out.println("0. Salir");
                System.out.print("Opción: ");
                opcion = sc.nextInt();
                sc.nextLine();

                switch (opcion) {
                    case 1: clasificacionCiclistas(conn); break;
                    case 2: clasificacionEquipos(conn); break;
                    case 3: rankingEtapas(conn); break;
                    case 0: System.out.println("Hasta luego."); break;
                    default: System.out.println("Opción no válida.");
                }

            } while (opcion != 0);

        } catch (SQLException e) {
            System.out.println("Error SQL: " + e.getMessage());
        }
    }
}

