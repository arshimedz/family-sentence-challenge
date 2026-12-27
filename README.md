# Family Game Night

A bilingual, local multiplayer sentence game. A laptop hosts a room and displays the results. Players join from their phones, write answers, and vote. The game runs without accounts or a database.

## Host a game

Use Java 17 or newer. For the first build, install Maven and connect to the internet so it can download the dependencies.

```sh
mvn clean package
java -jar target/family-sentence-challenge.jar
```

Open **http://localhost:8080** on the host laptop. Enter an optional room name, pick a bilingual prompt pack and choose one to five rounds. Create the room and leave the laptop awake with the app running. The packaged JAR serves its own scripts, styles and QR codes and can run without internet access.

Connect at least two phones to the same Wi-Fi as the laptop. Scan the QR code or type the displayed address into each phone and enter a nickname. If the laptop has multiple network addresses, select the Wi-Fi address in the lobby. The laptop browser at localhost controls the game. To play from the same laptop as well, open the displayed player link in a separate tab.

If a phone cannot connect, allow incoming connections to the chosen port on the laptop’s private network and check that the Wi-Fi allows devices to communicate. Guest Wi-Fi may isolate devices. To use a different port, add `--server.port=8090` to the Java command. The join link will use that port automatically.

## Play

- The host starts each round with a prompt from the selected pack or enters a custom prompt. Built-in prompts and controls are available in English and Arabic. Players choose their language independently.
- Players submit one answer each. The host sees the number submitted and can open voting once two answers are in.
- Answers are shuffled and authors remain hidden during voting. Each player can pick another player's answer and change their choice until the host reveals the result.
- Each vote earns one point. Ties share the win. The final scoreboard includes a recap of every round.
- Save a text recap, play again with the same players, or discard the game. Discarding deletes the saved room from this laptop.

## Local storage and recovery

The host saves one active game in `~/.family-game-night/active.json`. Set `GAME_DIRECTORY` to change that location. Restart the app with the same directory to resume. Phones remember their seat in the same browser at the same address. Use the same network address and port after a restart.

The old PostgreSQL service is no longer used. No database credentials or migration are required. This version starts with a new local game and makes no changes to any previously hosted database.
