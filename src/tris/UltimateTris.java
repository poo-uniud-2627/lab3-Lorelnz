// Ultimate Tris — Programmazione Orientata agli Oggetti e Laboratori, Udine, a.a. 2026-27
package tris;

import griglia.Griglia;   // vi servirà

/**
 * Una partita di Ultimate Tris: nove tris piccoli dentro un tris grande, 3 × 3.
 * Una casella si indica con quattro numeri da 0 a 2: rigaGrande e colonnaGrande dicono il tris
 * piccolo, riga e colonna la casella dentro il tris piccolo (dall'alto e da sinistra).
 *
 * Le regole:
 * 1. Comincia X; poi si gioca a turno. Si gioca in una casella vuota.
 * 2. La casella in cui si gioca manda l'altro nel tris piccolo nella stessa posizione: chi gioca
 *    nella casella (riga, colonna) di un tris piccolo manda l'avversario nel tris piccolo
 *    (riga, colonna) del tris grande. Alla prima mossa si gioca dove si vuole.
 * 3. Un tris piccolo lo vince chi ci fa tris per primo; da quel momento lì non si gioca più.
 *    Un tris piccolo pieno senza tris non lo vince nessuno.
 * 4. Se il tris piccolo dove si è mandati è già vinto o pieno, si gioca in qualunque tris piccolo
 *    non vinto e non pieno.
 * 5. Vince la partita chi vince tre tris piccoli in fila (riga, colonna o diagonale del tris grande):
 *    lì la partita finisce, e non si gioca più.
 *    Se non resta nessuna mossa possibile e nessuno ha vinto, la partita finisce pari.
 */
public class UltimateTris {
    // scrivete qui i campi che vi servono: le caselle in una Griglia (un tris piccolo è una
    // Griglia<Segno>, il tris grande una Griglia<Griglia<Segno>>), di chi è il turno, dove si è mandati

    private final Griglia<Griglia<Segno>> grande;
    private Segno turno;
    //queste variabili servono a vedere in quale tris piccolo stiamo giocando
    private int righaObbligata; // dove si vuole -1
    private int colonnaObbligata; // dove si vuole -1

    /** Una partita nuova: tutte le caselle vuote, tocca a X, si gioca dove si vuole. */
    public UltimateTris() {
        grande = new Griglia<>(3, 3);
        for(int r=0; r<3; r++) {
            for(int c=0; c<3; c++) {
                grande.metti(r, c, new Griglia<>(3,3));
            }
        }
        turno = Segno.X;
        righaObbligata = -1;
        colonnaObbligata = -1;
    }

    /** Chi deve giocare adesso: X o O. */
    public Segno getTurno() {
        return turno; // scrivete qui
    }

    /** Il segno nella casella, o null se è vuota. Se uno dei numeri non è fra 0 e 2 lancia IllegalArgumentException. */
    public Segno get(int rigaGrande, int colonnaGrande, int riga, int colonna) {
        Griglia<Segno> trisPiccolo = grande.get(rigaGrande, colonnaGrande);
        return trisPiccolo.get(riga, colonna);
    }

    /** Chi ha vinto il tris piccolo (rigaGrande, colonnaGrande), o null se non l'ha vinto nessuno. Se fuori, IllegalArgumentException. */
    public Segno getVincitore(int rigaGrande, int colonnaGrande) {
        Griglia<Segno> trisPiccolo = grande.get(rigaGrande, colonnaGrande);
        return trisPiccolo.tris(); 
    }

    /** Chi ha vinto la partita, o null se non l'ha vinta nessuno (ancora, o perché è finita pari). */
    public Segno getVincitore() {
        Griglia<Segno> finale = new Griglia<>(3, 3);
        for(int r=0; r<3; r++) {
            for(int c=0; c<3; c++) {
                if(getVincitore(r, c) != null) {
                    finale.metti(r, c, getVincitore(r, c));
                }
            }
        }
        return finale.tris();
    }

    /** Vero se la partita è finita: qualcuno l'ha vinta, o non resta nessuna mossa possibile. */
    public boolean isFinita() {
        if(getVincitore() != null) {
            return true;
        }
        for (Griglia<Segno> piccola : grande) {
            if(isAperta(piccola)) {
                return false;
            }
        }
        return true;
    }

    private boolean isAperta(Griglia<Segno> piccola) {
        return (!piccola.isPiena() && piccola.tris() == null);
    }

    /**
     * Vero se chi ha il turno può giocare in quella casella, secondo le regole: i numeri fra 0 e 2,
     * la partita non finita, la casella vuota, il tris piccolo non vinto, e quello dove si è mandati
     * (o uno qualunque non vinto e non pieno, se quello dove si è mandati è vinto o pieno).
     */
    public boolean isValida(int rigaGrande, int colonnaGrande, int riga, int colonna) {
        if(!grande.isDentro(rigaGrande, colonnaGrande)) {
            return false;
        }
        Griglia<Segno> trisPiccolo = grande.get(rigaGrande, colonnaGrande);
        if(!trisPiccolo.isDentro(riga, colonna)) {
            return false;
        }
        if(!isAperta(trisPiccolo)) {
            return false;
        }
        if(isFinita()) {
            return false;
        }
        if(righaObbligata != -1 && isAperta(grande.get(righaObbligata, colonnaObbligata))) {
            if(righaObbligata != rigaGrande || colonnaObbligata != colonnaGrande) {
                return false;
            }
        }
        if(trisPiccolo.isVuota(riga, colonna)) {
            return true;
        }
        return false;
    }

    /**
     * Mette il segno di chi ha il turno nella casella, e passa il turno all'altro.
     * Se la mossa non è valida (isValida è falso) lancia IllegalArgumentException, e la partita non cambia.
     */
    public void gioca(int rigaGrande, int colonnaGrande, int riga, int colonna) {
        if(!isValida(rigaGrande, colonnaGrande, riga, colonna)) {
            throw new IllegalArgumentException("I valori inseriti non sono validi");
        }
        Griglia<Segno> trisPiccolo = grande.get(rigaGrande, colonnaGrande);
        trisPiccolo.metti(riga, colonna, turno);
        righaObbligata = riga;
        colonnaObbligata = colonna;
        turno = turno.altro();
    }

    
}
