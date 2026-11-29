package nangorblast.engine.input;

/**
 * Sumber tombol. Apa pun sumbernya (terminal atau jendela GUI), hasilnya
 * cuma satu: karakter yang dimasukkan ke antrean milik GameLoop.
 */
public interface InputSource {

    void start();

    void stop();
}
