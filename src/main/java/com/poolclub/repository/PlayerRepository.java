
package com.poolclub.repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PlayerRepository {

    private static final int PLAYER_ID = 1;
    private static final int FREE_CUE_ID = 1;
    private static final int TEST_MONEY = 100000;

    // Создание игрока и подготовка его данных
    public void ensureDefault() {
        try (Connection c = Database.open()) {

            try (PreparedStatement p = c.prepareStatement(
                    "INSERT OR IGNORE INTO player(id, name, coins, experience) " +
                            "VALUES(1, ?, 0, 0)")) {

                p.setString(1, "Игрок");
                p.executeUpdate();
            }

            // Таблица для сохранения выбранного кия
            try (Statement s = c.createStatement()) {
                s.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS selected_cue (" +
                                "player_id INTEGER PRIMARY KEY, " +
                                "cue_id INTEGER NOT NULL)"
                );
            }

            // Классический кий доступен бесплатно
            try (PreparedStatement p = c.prepareStatement(
                    "INSERT OR IGNORE INTO owned_cue(player_id, cue_id) " +
                            "VALUES(1, 1)")) {

                p.executeUpdate();
            }

            // Если кий ещё не выбран — выбираем классический
            try (PreparedStatement p = c.prepareStatement(
                    "INSERT OR IGNORE INTO selected_cue(player_id, cue_id) " +
                            "VALUES(1, 1)")) {

                p.executeUpdate();
            }

        } catch (SQLException e) {
            throw new RuntimeException("Ошибка создания игрока", e);
        }
    }

    // Получение количества монет
    public int coins() {
        try (Connection c = Database.open();
             PreparedStatement p = c.prepareStatement(
                     "SELECT coins FROM player WHERE id = ?")) {

            p.setInt(1, PLAYER_ID);

            try (ResultSet r = p.executeQuery()) {
                return r.next() ? r.getInt("coins") : 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    // Быстрое получение 100 000 монет
    public void addTestMoney() {
        addCoins(TEST_MONEY);
    }

    // Добавление монет
    public void addCoins(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException(
                    "Количество монет должно быть больше нуля"
            );
        }

        try (Connection c = Database.open();
             PreparedStatement p = c.prepareStatement(
                     "UPDATE player SET coins = coins + ? WHERE id = ?")) {

            p.setInt(1, amount);
            p.setInt(2, PLAYER_ID);
            p.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    // Покупка кия
    public void buyCue(int cueId, int price) {

        if (cueId <= 0 || price < 0) {
            throw new IllegalArgumentException("Некорректные данные кия");
        }

        try (Connection c = Database.open()) {

            c.setAutoCommit(false);

            try {
                // Проверяем, не куплен ли кий ранее
                if (isCueOwned(c, cueId)) {
                    selectCue(c, cueId);
                    c.commit();
                    return;
                }

                // Проверяем баланс
                try (PreparedStatement p = c.prepareStatement(
                        "SELECT coins FROM player WHERE id = ?")) {

                    p.setInt(1, PLAYER_ID);

                    try (ResultSet r = p.executeQuery()) {
                        if (!r.next() || r.getInt("coins") < price) {
                            throw new IllegalStateException(
                                    "Недостаточно монет"
                            );
                        }
                    }
                }

                // Списываем монеты
                try (PreparedStatement p = c.prepareStatement(
                        "UPDATE player SET coins = coins - ? WHERE id = ?")) {

                    p.setInt(1, price);
                    p.setInt(2, PLAYER_ID);
                    p.executeUpdate();
                }

                // Сохраняем покупку
                try (PreparedStatement p = c.prepareStatement(
                        "INSERT OR IGNORE INTO owned_cue(player_id, cue_id) " +
                                "VALUES(?, ?)")) {

                    p.setInt(1, PLAYER_ID);
                    p.setInt(2, cueId);
                    p.executeUpdate();
                }

                // Сразу надеваем купленный кий
                selectCue(c, cueId);

                c.commit();

            } catch (Exception e) {
                c.rollback();
                throw e;
            }

        } catch (Exception e) {
            throw new RuntimeException("Не удалось купить кий", e);
        }
    }

    // Проверка: куплен ли кий
    private boolean isCueOwned(Connection c, int cueId)
            throws SQLException {

        try (PreparedStatement p = c.prepareStatement(
                "SELECT 1 FROM owned_cue WHERE player_id = ? AND cue_id = ?")) {

            p.setInt(1, PLAYER_ID);
            p.setInt(2, cueId);

            try (ResultSet r = p.executeQuery()) {
                return r.next();
            }
        }
    }

    // Выбор кия внутри транзакции
    private void selectCue(Connection c, int cueId)
            throws SQLException {

        try (PreparedStatement p = c.prepareStatement(
                "INSERT OR REPLACE INTO selected_cue(player_id, cue_id) " +
                        "VALUES(?, ?)")) {

            p.setInt(1, PLAYER_ID);
            p.setInt(2, cueId);
            p.executeUpdate();
        }
    }

    // Выбрать уже купленный кий
    public void equipCue(int cueId) {
        try (Connection c = Database.open()) {

            if (!isCueOwned(c, cueId)) {
                throw new IllegalStateException("Этот кий ещё не куплен");
            }

            selectCue(c, cueId);

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    // Получить ID выбранного кия
    public int selectedCue() {
        try (Connection c = Database.open();
             PreparedStatement p = c.prepareStatement(
                     "SELECT cue_id FROM selected_cue WHERE player_id = ?")) {

            p.setInt(1, PLAYER_ID);

            try (ResultSet r = p.executeQuery()) {
                return r.next() ? r.getInt("cue_id") : FREE_CUE_ID;
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    // Получить список всех купленных киев
    public List<Integer> ownedCues() {
        List<Integer> cues = new ArrayList<>();

        try (Connection c = Database.open();
             PreparedStatement p = c.prepareStatement(
                     "SELECT cue_id FROM owned_cue WHERE player_id = ? " +
                             "ORDER BY cue_id")) {

            p.setInt(1, PLAYER_ID);

            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    cues.add(r.getInt("cue_id"));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return cues;
    }

    // Проверка наличия конкретного кия
    public boolean ownsCue(int cueId) {
        try (Connection c = Database.open()) {
            return isCueOwned(c, cueId);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    // Награда за игру
    public void reward(int coins, int xp) {
        try (Connection c = Database.open();
             PreparedStatement p = c.prepareStatement(
                     "UPDATE player SET coins = coins + ?, " +
                             "experience = experience + ? WHERE id = ?")) {

            p.setInt(1, coins);
            p.setInt(2, xp);
            p.setInt(3, PLAYER_ID);
            p.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    // Сохранение результата игры
    public void saveGame(String mode, boolean won, int shots) {
        try (Connection c = Database.open();
             PreparedStatement p = c.prepareStatement(
                     "INSERT INTO game_result(player_id, mode, won, shots) " +
                             "VALUES(1, ?, ?, ?)")) {

            p.setString(1, mode);
            p.setInt(2, won ? 1 : 0);
            p.setInt(3, shots);
            p.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
