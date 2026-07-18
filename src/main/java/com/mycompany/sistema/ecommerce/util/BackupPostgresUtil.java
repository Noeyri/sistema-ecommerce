package com.mycompany.sistema.ecommerce.util;

import com.mycompany.sistema.ecommerce.conexion.ConexionPostgres;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/*
    Backup y restauracion COMPLETA de la base de datos PostgreSQL, hechos
    con JDBC puro (sin depender del binario externo pg_dump/pg_restore,
    que puede no estar instalado/en el PATH del servidor). Es especifico
    de las 4 tablas de este sistema (no un dumper generico de cualquier
    base), pero no exige que el llamador conozca sus columnas: estas se
    leen en runtime via ResultSetMetaData.

    Formato del archivo generado: texto SQL plano, UN statement por
    linea (TRUNCATE + INSERT), para que la restauracion pueda parsearlo
    de forma simple y segura via BufferedReader.lines(). Por eso, al
    generar los INSERT, los valores de texto se sanean quitando saltos
    de linea (ver escaparTexto).
 */
public final class BackupPostgresUtil {

    // Orden de dependencia (padre -> hijo) segun las FK de ecommerce.sql:
    // usuarios y productos no dependen de nadie; pedidos depende de
    // usuarios; detalle_pedido depende de pedidos y productos.
    private static final String[] TABLAS = {"usuarios", "productos", "pedidos", "detalle_pedido"};

    // Nombre de la columna PK de tipo SERIAL de cada tabla, usada para
    // reajustar la secuencia despues de restaurar (ver comentario en
    // restoreDump).
    private static final String[] PK = {"id_usuario", "id_producto", "id_pedido", "id_detalle"};

    private static final DateTimeFormatter FECHA_ISO = DateTimeFormatter.ISO_LOCAL_DATE;

    private BackupPostgresUtil() {
        // Clase utilitaria: no se instancia
    }

    /*
        Genera el dump completo: un TRUNCATE de las 4 tablas (en cascada,
        para no fallar por las FK sea cual sea el orden) seguido de un
        INSERT por cada fila existente, tabla por tabla en orden de
        dependencia.
     */
    public static String generarDump() throws SQLException {
        StringBuilder sb = new StringBuilder();
        sb.append("-- Backup completo de PostgreSQL (base de datos ecommerce)\n");
        sb.append("-- Generado por el modulo de Reportes > Base de datos\n");
        sb.append("-- Formato propio de este sistema: un statement por linea.\n\n");
        sb.append("TRUNCATE TABLE ").append(String.join(", ", TABLAS)).append(" RESTART IDENTITY CASCADE;\n\n");

        try (Connection con = ConexionPostgres.obtenerConexion()) {
            for (String tabla : TABLAS) {
                sb.append("-- Tabla: ").append(tabla).append("\n");
                volcarTabla(con, tabla, sb);
                sb.append("\n");
            }
        }
        return sb.toString();
    }

    private static void volcarTabla(Connection con, String tabla, StringBuilder sb) throws SQLException {
        String sql = "SELECT * FROM " + tabla;
        try (Statement st = con.createStatement();
                ResultSet rs = st.executeQuery(sql)) {
            ResultSetMetaData meta = rs.getMetaData();
            int columnas = meta.getColumnCount();
            String[] nombresColumnas = new String[columnas];
            for (int i = 1; i <= columnas; i++) {
                nombresColumnas[i - 1] = meta.getColumnName(i);
            }
            String listaColumnas = String.join(", ", nombresColumnas);

            while (rs.next()) {
                sb.append("INSERT INTO ").append(tabla).append(" (").append(listaColumnas).append(") VALUES (");
                for (int i = 1; i <= columnas; i++) {
                    if (i > 1) {
                        sb.append(", ");
                    }
                    sb.append(formatearValor(rs, i));
                }
                sb.append(");\n");
            }
        }
    }

    private static String formatearValor(ResultSet rs, int columna) throws SQLException {
        Object valor = rs.getObject(columna);
        if (valor == null || rs.wasNull()) {
            return "NULL";
        }
        if (valor instanceof Number) {
            return valor.toString();
        }
        if (valor instanceof Boolean) {
            return valor.toString();
        }
        if (valor instanceof Date fecha) {
            return "'" + fecha.toLocalDate().format(FECHA_ISO) + "'";
        }
        if (valor instanceof BigDecimal decimal) {
            return decimal.toPlainString();
        }
        // Cualquier otro tipo (VARCHAR, TEXT, etc.) se trata como texto.
        return "'" + escaparTexto(valor.toString()) + "'";
    }

    // Escapa comillas simples (duplicandolas, la convencion estandar de
    // SQL) y quita saltos de linea para que el archivo siga siendo
    // "un statement por linea" y la restauracion lo pueda parsear con
    // un simple lector linea a linea.
    private static String escaparTexto(String texto) {
        return texto.replace("'", "''").replace("\r", " ").replace("\n", " ");
    }

    /*
        Restaura el dump: ejecuta cada linea no vacia / no comentario
        dentro de UNA sola transaccion JDBC (todo o nada). Al finalizar,
        reajusta las secuencias SERIAL de cada tabla al maximo id
        insertado, porque los INSERT del dump traen el id explicito y no
        pasan por nextval(), asi que la secuencia quedaria desincronizada
        (proximos INSERT sin id chocarian con ids ya existentes).
     */
    public static void restaurarDump(String contenido) throws SQLException {
        List<String> statements = new ArrayList<>();
        for (String linea : contenido.split("\n")) {
            String l = linea.trim();
            if (l.isEmpty() || l.startsWith("--")) {
                continue;
            }
            statements.add(l);
        }

        try (Connection con = ConexionPostgres.obtenerConexion()) {
            con.setAutoCommit(false);
            try (Statement st = con.createStatement()) {
                for (String statement : statements) {
                    st.execute(statement);
                }
                for (int i = 0; i < TABLAS.length; i++) {
                    reajustarSecuencia(con, TABLAS[i], PK[i]);
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    private static void reajustarSecuencia(Connection con, String tabla, String columnaPk) throws SQLException {
        String sql = "SELECT setval(pg_get_serial_sequence(?, ?), COALESCE(MAX(" + columnaPk + "), 1)) FROM " + tabla;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tabla);
            ps.setString(2, columnaPk);
            ps.execute();
        }
    }
}