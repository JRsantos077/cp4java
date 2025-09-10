package br.com.fiap.model;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MensagemRepository {

    private static final String URL  = "jdbc:oracle:thin:@oracle.fiap.com.br:1521:orcl";
    private static final String USER = "rm565699";
    private static final String PASS = "270207";

    static {
        try {
            Class.forName("oracle.jdbc.OracleDriver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Driver JDBC do Oracle não encontrado no classpath.", e);
        }
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    private long nextId(Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT seq_mensagem.NEXTVAL FROM dual");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getLong(1);
        }
    }

    public void save(Mensagem m) {
        String sql = "INSERT INTO tbl_mensagem (id, assunto, destinatario, remetente, data_envio, conteudo, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (m.getId() == 0) {
                m.setId(nextId(conn));
            }

            ps.setLong(1, m.getId());
            ps.setString(2, m.getAssunto());
            ps.setString(3, m.getDestinatario());
            ps.setString(4, m.getRemetente());
            ps.setDate(5, Date.valueOf(m.getData())); // LocalDate -> java.sql.Date
            ps.setString(6, m.getConteudo());
            ps.setInt(7, m.getStatus());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar mensagem: " + e.getMessage(), e);
        }
    }

    public void update(Mensagem m) {
        String sql = "UPDATE tbl_mensagem " +
                "SET assunto=?, destinatario=?, remetente=?, data_envio=?, conteudo=?, status=? " +
                "WHERE id=?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, m.getAssunto());
            ps.setString(2, m.getDestinatario());
            ps.setString(3, m.getRemetente());
            ps.setDate(4, Date.valueOf(m.getData()));
            ps.setString(5, m.getConteudo());
            ps.setInt(6, m.getStatus());
            ps.setLong(7, m.getId());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar mensagem: " + e.getMessage(), e);
        }
    }

    public Mensagem retrieveById(long id) {
        String sql = "SELECT id, assunto, destinatario, remetente, data_envio, conteudo, status " +
                "FROM tbl_mensagem WHERE id=?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
                return null;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar por ID: " + e.getMessage(), e);
        }
    }

    public List<Mensagem> retrieveByDate(LocalDate data) {
        String sql = "SELECT id, assunto, destinatario, remetente, data_envio, conteudo, status " +
                "FROM tbl_mensagem WHERE TRUNC(data_envio) = ?";
        List<Mensagem> lista = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(data));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(map(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar por data: " + e.getMessage(), e);
        }
        return lista;
    }

    public List<Mensagem> retrieveBySender(String sender) {
        String sql = "SELECT id, assunto, destinatario, remetente, data_envio, conteudo, status " +
                "FROM tbl_mensagem WHERE LOWER(remetente) LIKE LOWER(?)";
        List<Mensagem> lista = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + sender + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(map(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar por remetente: " + e.getMessage(), e);
        }
        return lista;
    }

    public void delete(long id) {
        String sql = "DELETE FROM tbl_mensagem WHERE id=?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao deletar mensagem: " + e.getMessage(), e);
        }
    }

    private Mensagem map(ResultSet rs) throws SQLException {
        Mensagem m = new Mensagem();
        m.setId(rs.getLong("id"));
        m.setAssunto(rs.getString("assunto"));
        m.setDestinatario(rs.getString("destinatario"));
        m.setRemetente(rs.getString("remetente"));
        m.setData(rs.getDate("data_envio").toLocalDate());
        m.setConteudo(rs.getString("conteudo"));
        m.setStatus(rs.getInt("status"));
        return m;
    }
}
 