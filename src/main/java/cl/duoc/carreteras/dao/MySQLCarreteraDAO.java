package cl.duoc.carreteras.dao;

import cl.duoc.carreteras.conexion.ConexionBD;
import cl.duoc.carreteras.model.Carretera;
import cl.duoc.carreteras.model.CarreteraConcesionada;
import cl.duoc.carreteras.model.CarreteraEstatal;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

    public class MySQLCarreteraDAO implements CarreteraDAO{
    public static final String SQL_SELECT_ALL = "SELECT * FROM carretera;";
    public static final String SQL_INSERT_CONCESIONADA = "insert into carretera (id_tipo, codigo, numero_pistas, longitud_km, tarifa_peaje, iluminada, tag_habilitado) values (1,?,?,?,?,?,?);";
    public static final String SQL_INSERT_ESTATAL = "insert into carretera (id_tipo, codigo, numero_pistas, longitud_km, altitud_maxima) values (2,?,?,?,?);";
    public static final String SQL_UPDATE = "UPDATE carretera SET id_tipo = ?, codigo = ?, numero_pistas = ?, longitud_km = ?, tarifa_peaje = ?, iluminada = ?, tag_habilitado = ?, altitud_maxima = ? WHERE id = ?;";
    public static final String SQL_DELETE = "DELETE FROM carretera WHERE id = ?";

    @Override
    public List<Carretera> obtenerTodos() throws PersistenciaException {
        ArrayList<Carretera> carreteras = new ArrayList<>();
        try(
                Connection con = ConexionBD.getConnection();
                PreparedStatement ps = con.prepareStatement(SQL_SELECT_ALL);
        ) {
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Carretera carretera;
                int id = rs.getInt("id");
                String codigo = rs.getString("codigo");
                int numeroPistas = rs.getInt("numero_pistas");
                double longitudKm = rs.getDouble("longitud_km");
                int tipo =  rs.getInt("id_tipo");
                if(tipo==1){
                    //Concesionario
                    double tarifaPeaje = rs.getDouble("tarifa_peaje");
                    boolean iluminada = rs.getBoolean("iluminada");
                    boolean tagHabilitado = rs.getBoolean("tag_habilitado");

                    CarreteraConcesionada carreteraConcesionada;
                    carreteraConcesionada = new CarreteraConcesionada(codigo, numeroPistas, longitudKm, tarifaPeaje, iluminada);

                    carreteraConcesionada.setTagHabilitado(tagHabilitado);
                    carretera = carreteraConcesionada;
                }else {
                    //Estatal
                    double altitudMaxima =  rs.getDouble("altitud_maxima");

                    carretera = new CarreteraEstatal(codigo, numeroPistas, longitudKm, altitudMaxima);
                }

                carretera.setId(id);

                carreteras.add(carretera);
            }
        }catch (SQLException e){
            throw new PersistenciaException("Error en la lectura del codigo" ,e);
        }


        return carreteras;
    }

    @Override
    public void insertar(Carretera carretera) throws PersistenciaException {
        String sql = (carretera instanceof CarreteraConcesionada)?SQL_INSERT_CONCESIONADA:SQL_INSERT_ESTATAL;
        try(
                Connection con = ConexionBD.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ){
            ps.setString(1, carretera.getCodigo());
            ps.setInt(2, carretera.getNumeroPistas());
            ps.setDouble(3, carretera.getLongitudKm());

            if (carretera instanceof CarreteraConcesionada){
                CarreteraConcesionada carreteraConcesionada = (CarreteraConcesionada) carretera;
                ps.setDouble(4, carreteraConcesionada.getTarifaPeaje());
                ps.setBoolean(5, carreteraConcesionada.isIluminada());
                ps.setBoolean(6, carreteraConcesionada.isTagHabilitado());
            }else {
                CarreteraEstatal carreteraEstatal = (CarreteraEstatal) carretera;
                ps.setDouble(4, carreteraEstatal.getAltitudMaxima());
            }
            ps.executeUpdate();

        }catch (SQLException e){
            throw new PersistenciaException("Error en la inserción" ,e);
        }
    }

    @Override
    public void actualizar(Carretera carretera) throws PersistenciaException {
        try(
                Connection con = ConexionBD.getConnection();
                PreparedStatement ps = con.prepareStatement(SQL_UPDATE);
        ){
            ps.setString(2, carretera.getCodigo());
            ps.setInt(3, carretera.getNumeroPistas());
            ps.setDouble(4, carretera.getLongitudKm());
            if(carretera instanceof CarreteraConcesionada){
                ps.setInt(1,1);
                CarreteraConcesionada carreteraConcesionada = (CarreteraConcesionada) carretera;
                ps.setDouble(5, carreteraConcesionada.getTarifaPeaje());
                ps.setBoolean(6, carreteraConcesionada.isIluminada());
                ps.setBoolean(7, carreteraConcesionada.isTagHabilitado());
                ps.setNull(8, Types.DOUBLE);
            }else{
                CarreteraEstatal carreteraEstatal = (CarreteraEstatal) carretera;
                ps.setInt(1,2);
                ps.setNull(5, Types.DOUBLE);
                ps.setNull(6, Types.BOOLEAN);
                ps.setNull(7, Types.BOOLEAN);
                ps.setDouble(8, carreteraEstatal.getAltitudMaxima());

            }
            ps.setInt(9,carretera.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar",e);
        }

    }

        @Override
        public void eliminar(int id) throws PersistenciaException {
            try (
                    Connection con = ConexionBD.getConnection();
                    PreparedStatement ps = con.prepareStatement(SQL_DELETE);
            ) {
                ps.setInt(1, id);
                ps.executeUpdate();
            } catch (SQLException e) {
                throw new PersistenciaException("Error en la eliminación", e);
            }
        }
    }