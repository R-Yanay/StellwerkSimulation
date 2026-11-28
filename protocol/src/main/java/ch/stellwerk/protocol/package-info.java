/**
 * Telegramme des eigenen binären Protokolls zwischen Zug und Stellwerk.
 *
 * <p>Jedes Telegramm ist ein unveränderlicher {@code record}, der das gemeinsame
 * {@code sealed interface} {@link ch.stellwerk.protocol.Telegram} implementiert.
 * Die Byte-Codes stehen in {@link ch.stellwerk.protocol.TelegramType} und
 * {@link ch.stellwerk.protocol.ReasonCode}. Das vollständige Byte-Layout ist in
 * {@code docs/protokoll.md} beschrieben.
 *
 * <p>Das Package ist reines Java ohne Abhängigkeiten und wird von Stellwerk und
 * Zug-Simulator gemeinsam genutzt.
 */
package ch.stellwerk.protocol;
