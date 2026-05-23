package com.example.seabattle;

import android.os.Bundle;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    //КОНСТАНТЫ

    private static final int GRID_SIZE = 8; //Размер игрового поля 8x8
    private static final int EMPTY = 0; //Пустая клетка
    private static final int SHIP = 1;//Корабль
    private static final int MINE = 2;//Мина

    //ИГРОВЫЕ ПОЛЯ

    private int[][] playerField = new int[GRID_SIZE][GRID_SIZE];//Поле игрока (корабли и мины)
    private int[][] computerField = new int[GRID_SIZE][GRID_SIZE];
    private boolean[][] playerShots = new boolean[GRID_SIZE][GRID_SIZE];//Куда стрелял игрок
    private boolean[][] computerShots = new boolean[GRID_SIZE][GRID_SIZE];   // Куда стрелял компьютер

    // ==================== КНОПКИ ====================

    private Button[][] playerButtons = new Button[GRID_SIZE][GRID_SIZE];     // Кнопки поля игрока
    private Button[][] computerButtons = new Button[GRID_SIZE][GRID_SIZE];   // Кнопки поля компьютера

    // ==================== ТЕКСТОВЫЕ ПОЛЯ ====================

    private TextView statusText;           // Строка статуса (вверху)
    private TextView playerShipsInfo;      // Счётчик кораблей игрока
    private TextView computerShipsInfo;    // Счётчик кораблей компьютера

    // ==================== СОСТОЯНИЕ ИГРЫ ====================

    private boolean playerTurn = true;        // Чей сейчас ход (true - игрок, false - компьютер)
    private boolean playerSkipNext = false;   // Должен ли игрок пропустить следующий ход
    private boolean computerSkipNext = false; // Должен ли компьютер пропустить следующий ход

    // Списки кораблей (для отслеживания попаданий)
    private ArrayList<Ship> playerShips = new ArrayList<>();
    private ArrayList<Ship> computerShips = new ArrayList<>();

    //ЖИЗНЕННЫЙ ЦИКЛ

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        //Привязка элементов интерфейса
        statusText = findViewById(R.id.statusText);
        playerShipsInfo = findViewById(R.id.playerShipsInfo);
        computerShipsInfo = findViewById(R.id.computerShipsInfo);

        //Кнопка новой игры
        Button resetButton = findViewById(R.id.resetButton);
        resetButton.setOnClickListener(v -> resetGame());

        //Создание игровых сеток и запуск
        setupGrids();
        startNewGame();
    }

    //СОЗДАНИЕ СЕТОК

    private void setupGrids() {
        GridLayout playerGrid = findViewById(R.id.playerGrid);
        GridLayout computerGrid = findViewById(R.id.computerGrid);

        //Вычисляем размер кнопки в зависимости от ширины экрана
        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        int buttonSize = screenWidth / (GRID_SIZE + 4);

        //Создаём кнопки для всех клеток поля
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                // ----- Кнопка поля игрока -----
                Button playerBtn = new Button(this);
                playerBtn.setText("");
                playerBtn.setTextSize(12);
                GridLayout.LayoutParams params = new GridLayout.LayoutParams();
                params.width = buttonSize;
                params.height = buttonSize;
                params.setMargins(1, 1, 1, 1);
                playerBtn.setLayoutParams(params);
                playerGrid.addView(playerBtn);
                playerButtons[i][j] = playerBtn;

                //Кнопка поля компьютера
                Button computerBtn = new Button(this);
                computerBtn.setText("?");
                computerBtn.setTextSize(12);
                GridLayout.LayoutParams params2 = new GridLayout.LayoutParams();
                params2.width = buttonSize;
                params2.height = buttonSize;
                params2.setMargins(1, 1, 1, 1);
                computerBtn.setLayoutParams(params2);

                //Обработчик нажатия на клетку компьютера
                final int row = i;
                final int col = j;
                computerBtn.setOnClickListener(v -> {
                    if (playerTurn && !playerSkipNext) {
                        makePlayerMove(row, col);  // Ход игрока
                    } else if (playerSkipNext) {
                        Toast.makeText(MainActivity.this, "Вы пропускаете ход!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(MainActivity.this, "Сейчас ход компьютера", Toast.LENGTH_SHORT).show();
                    }
                });
                computerGrid.addView(computerBtn);
                computerButtons[i][j] = computerBtn;
            }
        }
    }


    private void startNewGame() {
        // Очищаем все поля
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                playerField[i][j] = EMPTY;
                computerField[i][j] = EMPTY;
                playerShots[i][j] = false;
                computerShots[i][j] = false;
            }
        }

        //Очищаем списки кораблей
        playerShips.clear();
        computerShips.clear();

        //Сбрасываем состояние игры
        playerTurn = true;
        playerSkipNext = false;
        computerSkipNext = false;

        //Расставляем корабли и мины
        setupPlayerField();
        setupComputerField();

        //Обновляем отображение
        updatePlayerDisplay();
        clearComputerDisplay();

        statusText.setText("Игра началась! Ваш ход");
        updateShipsCount();
    }

    //РАССТАНОВКА КОРАБЛЕЙ И МИН

    private void setupPlayerField() {
        int[] shipsToPlace = {4, 3, 3, 2, 2, 2, 2, 2};

        //Расставляем корабли
        for (int size : shipsToPlace) {
            placeShipOnField(playerField, playerShips, size);
        }

        //Расставляем 2 мины на свободные клетки
        int minesPlaced = 0;
        while (minesPlaced < 2) {
            int row = (int) (Math.random() * GRID_SIZE);
            int col = (int) (Math.random() * GRID_SIZE);
            if (playerField[row][col] == EMPTY) {
                playerField[row][col] = MINE;
                minesPlaced++;
            }
        }
    }

    private void setupComputerField() {
        int[] shipsToPlace = {4, 3, 3, 2, 2, 2, 2, 2};

        for (int size : shipsToPlace) {
            placeShipOnField(computerField, computerShips, size);
        }

        //Расставляем 2 мины
        int minesPlaced = 0;
        while (minesPlaced < 2) {
            int row = (int) (Math.random() * GRID_SIZE);
            int col = (int) (Math.random() * GRID_SIZE);
            if (computerField[row][col] == EMPTY) {
                computerField[row][col] = MINE;
                minesPlaced++;
            }
        }
    }

    private void placeShipOnField(int[][] field, ArrayList<Ship> ships, int size) {
        int maxAttempts = 2000;
        int attempts = 0;
        boolean placed = false;

        while (!placed && attempts < maxAttempts) {
            attempts++;
            boolean horizontal = Math.random() > 0.5;  //Случайная ориентация
            int row, col;

            //Выбираем случайную позицию с учётом размера корабля
            if (horizontal) {
                row = (int) (Math.random() * GRID_SIZE);
                col = (int) (Math.random() * (GRID_SIZE - size + 1));
            } else {
                row = (int) (Math.random() * (GRID_SIZE - size + 1));
                col = (int) (Math.random() * GRID_SIZE);
            }

            //Проверяем, можно ли разместить корабль в этом месте
            if (canPlaceShip(field, row, col, size, horizontal)) {
                // Размещаем корабль
                for (int i = 0; i < size; i++) {
                    if (horizontal) {
                        field[row][col + i] = SHIP;
                    } else {
                        field[row + i][col] = SHIP;
                    }
                }
                ships.add(new Ship(size, row, col, horizontal));
                placed = true;
            }
        }

        //если не удалось разместить
        if (!placed) {
            for (int i = 0; i < GRID_SIZE && !placed; i++) {
                for (int j = 0; j < GRID_SIZE && !placed; j++) {
                    if (field[i][j] == EMPTY) {
                        field[i][j] = SHIP;
                        ships.add(new Ship(1, i, j, true));
                        placed = true;
                    }
                }
            }
        }
    }

    private boolean canPlaceShip(int[][] field, int row, int col, int size, boolean horizontal) {
        //Проверка выхода за границы
        if (horizontal && col + size > GRID_SIZE) return false;
        if (!horizontal && row + size > GRID_SIZE) return false;

        //Проверка соседних клеток
        for (int i = -1; i <= size; i++) {
            for (int j = -1; j <= 1; j++) {
                int checkRow, checkCol;
                if (horizontal) {
                    checkRow = row + j;
                    checkCol = col + i;
                } else {
                    checkRow = row + i;
                    checkCol = col + j;
                }

                if (checkRow >= 0 && checkRow < GRID_SIZE &&
                        checkCol >= 0 && checkCol < GRID_SIZE) {
                    if (field[checkRow][checkCol] != EMPTY) {
                        return false;   //Рядом есть другой корабль
                    }
                }
            }
        }
        return true;
    }

    //ОТОБРАЖЕНИЕ ПОЛЕЙ

    private void updatePlayerDisplay() {
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                if (playerField[i][j] == SHIP) {
                    playerButtons[i][j].setText("🚢");
                    playerButtons[i][j].setTextColor(0xFF37474F);
                    playerButtons[i][j].setBackgroundColor(0xFFB0BEC5);
                } else if (playerField[i][j] == MINE) {
                    playerButtons[i][j].setText("💣");
                    playerButtons[i][j].setTextColor(0xFFBF360C);
                    playerButtons[i][j].setBackgroundColor(0xFFFFCCBC);
                } else {
                    playerButtons[i][j].setText("~");
                    playerButtons[i][j].setTextColor(0xFF90A4AE);
                    playerButtons[i][j].setBackgroundColor(0xFFECEFF1);
                }
            }
        }
    }

    private void clearComputerDisplay() {
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                computerButtons[i][j].setText("?");
                computerButtons[i][j].setTextColor(0xFF607D8B);
                computerButtons[i][j].setBackgroundColor(0xFFECEFF1);
                computerButtons[i][j].setEnabled(true);
            }
        }
    }

    //ХОД ИГРОКА

    private void makePlayerMove(int row, int col) {
        //Проверяем, не стреляли ли уже сюда
        if (playerShots[row][col]) {
            Toast.makeText(this, "Уже стреляли!", Toast.LENGTH_SHORT).show();
            return;
        }

        playerShots[row][col] = true;
        int hit = computerField[row][col];

        if (hit == SHIP) {
            //ПОПАДАНИЕ
            computerButtons[row][col].setText("✗");
            computerButtons[row][col].setTextColor(0xFFFFFFFF);
            computerButtons[row][col].setBackgroundColor(0xFFD32F2F);

            Ship hitShip = findShipAt(computerShips, row, col);
            if (hitShip != null) {
                hitShip.hits++;
                if (hitShip.hits == hitShip.size) {
                    //Корабль уничтожен полностью
                    computerShips.remove(hitShip);
                    statusText.setText("Уничтожен " + hitShip.size + "-палубный! Ещё ход!");
                } else {
                    //Корабль ранен
                    statusText.setText("Попадание! Ещё ход!");
                }
            }

            updateShipsCount();

            //Проверка победы
            if (computerShips.isEmpty()) {
                statusText.setText("ПОБЕДА!");
                disableComputerButtons();
                return;
            }

            statusText.append(" Ваш ход!");  //Попал - ходит ещё

        } else if (hit == MINE) {
            //ПОПАДАНИЕ НА МИНУ
            computerButtons[row][col].setText("●");
            computerButtons[row][col].setTextColor(0xFFFFFFFF);
            computerButtons[row][col].setBackgroundColor(0xFFF57C00);
            statusText.setText("Минус ход!");
            computerSkipNext = true;      //Компьютер пропустит ход
            playerTurn = false;
            makeComputerMove();

        } else {
            //ПРОМАХ
            computerButtons[row][col].setText("·");
            computerButtons[row][col].setTextColor(0xFF607D8B);
            computerButtons[row][col].setBackgroundColor(0xFFCFD8DC);
            statusText.setText("Промах! Ход компьютера");
            playerTurn = false;
            makeComputerMove();
        }
    }

    //ХОД КОМПЬЮТЕРА

    private void makeComputerMove() {
        //Задержка
        new Thread(() -> {
            try {
                Thread.sleep(700);           //Задержка 0.7 секунды
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            runOnUiThread(() -> {
                //Если компьютер должен пропустить ход
                if (computerSkipNext) {
                    computerSkipNext = false;
                    playerTurn = true;
                    statusText.setText("Компьютер пропускает ход! Ваш ход");
                    return;
                }

                //Выбираем случайную непроверенную клетку
                int row, col;
                do {
                    row = (int) (Math.random() * GRID_SIZE);
                    col = (int) (Math.random() * GRID_SIZE);
                } while (computerShots[row][col]);

                computerShots[row][col] = true;
                int hit = playerField[row][col];

                if (hit == SHIP) {
                    //КОМПЬЮТЕР ПОПАЛ В КОРАБЛЬ
                    playerButtons[row][col].setText("✗");
                    playerButtons[row][col].setTextColor(0xFFFFFFFF);
                    playerButtons[row][col].setBackgroundColor(0xFFD32F2F);

                    Ship hitShip = findShipAt(playerShips, row, col);
                    if (hitShip != null) {
                        hitShip.hits++;
                        if (hitShip.hits == hitShip.size) {
                            playerShips.remove(hitShip);
                            statusText.setText("Компьютер уничтожил ваш " + hitShip.size + "-палубный! Ещё ход!");
                        } else {
                            statusText.setText("Компьютер попал! Ещё ход!");
                        }
                    }

                    updateShipsCount();

                    if (playerShips.isEmpty()) {
                        statusText.setText("ВЫ ПРОИГРАЛИ!");
                        disableComputerButtons();
                        return;
                    }

                    statusText.append(" Ход компьютера!");
                    makeComputerMove();  //Попал - ходит ещё

                } else if (hit == MINE) {
                    //КОМПЬЮТЕР ПОПАЛ НА МИНУ
                    playerButtons[row][col].setText("💣");
                    playerButtons[row][col].setTextColor(0xFFFFFFFF);
                    playerButtons[row][col].setBackgroundColor(0xFFF57C00);
                    statusText.setText("Компьютер подорвался! Вы не ходите!");
                    playerSkipNext = true;   //Игрок пропустит ход
                    playerTurn = true;

                } else {
                    //КОМПЬЮТЕР ПРОМАХНУЛСЯ
                    playerButtons[row][col].setText("·");
                    playerButtons[row][col].setTextColor(0xFF607D8B);
                    playerButtons[row][col].setBackgroundColor(0xFFCFD8DC);
                    statusText.setText("Компьютер промахнулся! Ваш ход");
                    playerTurn = true;
                }

                //Если игрок должен пропустить ход
                if (playerSkipNext && playerTurn) {
                    playerSkipNext = false;
                    playerTurn = false;
                    statusText.setText("Вы пропускаете ход! Ход компьютера");
                    makeComputerMove();
                }
            });
        }).start();
    }

    private Ship findShipAt(ArrayList<Ship> ships, int row, int col) {
        for (Ship ship : ships) {
            for (int i = 0; i < ship.size; i++) {
                int shipRow = ship.isHorizontal ? ship.row : ship.row + i;
                int shipCol = ship.isHorizontal ? ship.col + i : ship.col;
                if (shipRow == row && shipCol == col) {
                    return ship;
                }
            }
        }
        return null;
    }

    private void updateShipsCount() {
        playerShipsInfo.setText("Ваши: " + playerShips.size());
        computerShipsInfo.setText("Врага: " + computerShips.size());
    }

    private void disableComputerButtons() {
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                computerButtons[i][j].setEnabled(false);
            }
        }
    }

    private void resetGame() {
        startNewGame();
        Toast.makeText(this, "Новая игра!", Toast.LENGTH_SHORT).show();
    }

    //Для корабля

    private class Ship {
        int size;          //Размер корабля (2, 3 или 4)
        int row;           //Координата строки (верхняя или левая)
        int col;           //Координата столбца
        boolean isHorizontal;  //Ориентация (горизонтальная или вертикальная)
        int hits;          //Количество попаданий в корабль

        Ship(int size, int row, int col, boolean isHorizontal) {
            this.size = size;
            this.row = row;
            this.col = col;
            this.isHorizontal = isHorizontal;
            this.hits = 0;
        }
    }
}