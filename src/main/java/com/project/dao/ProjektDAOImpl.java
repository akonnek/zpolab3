package com.project.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.project.datasource.DataSource;
import com.project.model.Projekt;

public class ProjektDAOImpl implements ProjektDAO {

    @Override
    public void setProjekt(Projekt projekt) {

        boolean isInsert = projekt.getProjektId() == null;

        String query = isInsert
                ? "INSERT INTO projekt(nazwa, opis, dataczas_utworzenia, data_oddania) VALUES (?, ?, ?, ?)"
                : "UPDATE projekt SET nazwa = ?, opis = ?, dataczas_utworzenia = ?, data_oddania = ? WHERE projekt_id = ?";

        try (Connection connect = DataSource.getConnection();
             PreparedStatement prepStmt =
                     connect.prepareStatement(query,
                             Statement.RETURN_GENERATED_KEYS)) {

            prepStmt.setString(1, projekt.getNazwa());
            prepStmt.setString(2, projekt.getOpis());

            if (projekt.getDataCzasUtworzenia() == null)
                projekt.setDataCzasUtworzenia(LocalDateTime.now());

            prepStmt.setObject(3,
                    projekt.getDataCzasUtworzenia());

            prepStmt.setObject(4,
                    projekt.getDataOddania());

            if (!isInsert)
                prepStmt.setInt(5,
                        projekt.getProjektId());

            int liczbaDodanychWierszy =
                    prepStmt.executeUpdate();

            if (isInsert && liczbaDodanychWierszy > 0) {

                ResultSet keys =
                        prepStmt.getGeneratedKeys();

                if (keys.next()) {

                    projekt.setProjektId(
                            keys.getInt(1));
                }

                keys.close();
            }

        } catch (SQLException e) {

            throw new RuntimeException(e);
        }
    }

    @Override
    public Projekt getProjekt(Integer projektId) {

        String query =
                "SELECT * FROM projekt WHERE projekt_id = ?";

        try (Connection connect = DataSource.getConnection();
             PreparedStatement preparedStmt =
                     connect.prepareStatement(query)) {

            preparedStmt.setInt(1, projektId);

            try (ResultSet rs =
                         preparedStmt.executeQuery()) {

                if (rs.next()) {

                    Projekt projekt = new Projekt();

                    projekt.setProjektId(
                            rs.getInt("projekt_id"));

                    projekt.setNazwa(
                            rs.getString("nazwa"));

                    projekt.setOpis(
                            rs.getString("opis"));

                    projekt.setDataCzasUtworzenia(
                            rs.getObject(
                                    "dataczas_utworzenia",
                                    LocalDateTime.class));

                    projekt.setDataOddania(
                            rs.getObject(
                                    "data_oddania",
                                    LocalDate.class));

                    return projekt;
                }
            }

        } catch (SQLException e) {

            throw new RuntimeException(e);
        }

        return null;
    }

    @Override
    public void deleteProjekt(Integer projektId) {

        String query =
                "DELETE FROM projekt WHERE projekt_id = ?";

        try (Connection connect = DataSource.getConnection();
             PreparedStatement preparedStmt =
                     connect.prepareStatement(query)) {

            preparedStmt.setInt(1, projektId);

            preparedStmt.executeUpdate();

        } catch (SQLException e) {

            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Projekt> getProjekty(Integer offset,
                                     Integer limit) {

        List<Projekt> projekty = new ArrayList<>();

        String query =
                "SELECT * FROM projekt "
                + "ORDER BY dataczas_utworzenia DESC "
                + (limit != null ? " LIMIT ?" : "")
                + (offset != null ? " OFFSET ?" : "");

        try (Connection connect = DataSource.getConnection();
             PreparedStatement preparedStmt =
                     connect.prepareStatement(query)) {

            int i = 1;

            if (limit != null) {

                preparedStmt.setInt(i, limit);

                i++;
            }

            if (offset != null) {

                preparedStmt.setInt(i, offset);
            }

            try (ResultSet rs =
                         preparedStmt.executeQuery()) {

                while (rs.next()) {

                    Projekt projekt = new Projekt();

                    projekt.setProjektId(
                            rs.getInt("projekt_id"));

                    projekt.setNazwa(
                            rs.getString("nazwa"));

                    projekt.setOpis(
                            rs.getString("opis"));

                    projekt.setDataCzasUtworzenia(
                            rs.getObject(
                                    "dataczas_utworzenia",
                                    LocalDateTime.class));

                    projekt.setDataOddania(
                            rs.getObject(
                                    "data_oddania",
                                    LocalDate.class));

                    projekty.add(projekt);
                }
            }

        } catch (SQLException e) {

            throw new RuntimeException(e);
        }

        return projekty;
    }

    @Override
    public List<Projekt> getProjektyWhereNazwaLike(
            String nazwa,
            Integer offset,
            Integer limit) {

        List<Projekt> projekty = new ArrayList<>();

        String query =
                "SELECT * FROM projekt "
                + "WHERE LOWER(nazwa) LIKE ? "
                + "ORDER BY dataczas_utworzenia DESC "
                + "LIMIT ? OFFSET ?";

        try (Connection connect = DataSource.getConnection();
             PreparedStatement preparedStmt =
                     connect.prepareStatement(query)) {

            preparedStmt.setString(
                    1,
                    "%" + nazwa.toLowerCase() + "%");

            preparedStmt.setInt(2, limit);

            preparedStmt.setInt(3, offset);

            try (ResultSet rs =
                         preparedStmt.executeQuery()) {

                while (rs.next()) {

                    Projekt projekt = new Projekt();

                    projekt.setProjektId(
                            rs.getInt("projekt_id"));

                    projekt.setNazwa(
                            rs.getString("nazwa"));

                    projekt.setOpis(
                            rs.getString("opis"));

                    projekt.setDataCzasUtworzenia(
                            rs.getObject(
                                    "dataczas_utworzenia",
                                    LocalDateTime.class));

                    projekt.setDataOddania(
                            rs.getObject(
                                    "data_oddania",
                                    LocalDate.class));

                    projekty.add(projekt);
                }
            }

        } catch (SQLException e) {

            throw new RuntimeException(e);
        }

        return projekty;
    }

    @Override
    public List<Projekt> getProjektyWhereDataOddaniaIs(
            LocalDate dataOddania,
            Integer offset,
            Integer limit) {
        return null;
    }

    @Override
    public int getRowsNumber() {

        String query =
                "SELECT COUNT(*) FROM projekt";

        try (Connection connect = DataSource.getConnection();
             PreparedStatement preparedStmt =
                     connect.prepareStatement(query);
             ResultSet rs =
                     preparedStmt.executeQuery()) {

            if (rs.next()) {

                return rs.getInt(1);
            }

        } catch (SQLException e) {

            throw new RuntimeException(e);
        }

        return 0;
    }

    @Override
    public int getRowsNumberWhereNazwaLike(
            String nazwa) {

        String query =
                "SELECT COUNT(*) "
                + "FROM projekt "
                + "WHERE LOWER(nazwa) LIKE ?";

        try (Connection connect = DataSource.getConnection();
             PreparedStatement preparedStmt =
                     connect.prepareStatement(query)) {

            preparedStmt.setString(
                    1,
                    "%" + nazwa.toLowerCase() + "%");

            try (ResultSet rs =
                         preparedStmt.executeQuery()) {

                if (rs.next()) {

                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {

            throw new RuntimeException(e);
        }

        return 0;
    }

    @Override
    public int getRowsNumberWhereDataOddaniaIs(
            LocalDate dataOddania) {
        return 0;
    }
}