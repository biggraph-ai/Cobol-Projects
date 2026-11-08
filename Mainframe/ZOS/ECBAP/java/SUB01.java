package Mainframe.ZOS.ECBAP.java;

/**
 * Java translation of COBOL program SUB01.
 *
 * The original COBOL program receives seven parameters (LF-A … LF-G) from its caller,
 * moves a literal "SUB1" into all of them, calls a static program SUB03 passing three
 * working‑storage fields (CF-D, CF-E, CF-F), copies those fields back into the caller's
 * parameters LF-D, LF-E, LF-F, then performs a dynamic call to a program whose name is
 * stored in G_PROG (set to "SUB04") passing LF-G.
 *
 * In Java we model the parameters as a simple mutable holder class. The static call
 * is represented by a direct method invocation of Sub03.process(...). The dynamic
 * call is simulated via reflection – the program name is resolved to a class that
 * implements the SubProgram interface.
 */
public class SUB01 {
    /** Simple holder for the seven linkage parameters. */
    public static class Linkage {
        public String LF_A = "";
        public String LF_B = "";
        public String LF_C = "";
        public String LF_D = "";
        public String LF_E = "";
        public String LF_F = "";
        public String LF_G = "";
    }

    /** Working‑storage fields used only inside this program. */
    private String CF_D = "";
    private String CF_E = "";
    private String CF_F = "";
    private String G_PROG = "";

    /** Entry point that mimics the COBOL PROCEDURE DIVISION USING clause. */
    public void execute(Linkage link) {
        // Initialise all linkage fields to the literal "SUB1"
        link.LF_A = "SUB1";
        link.LF_B = "SUB1";
        link.LF_C = "SUB1";
        link.LF_D = "SUB1";
        link.LF_E = "SUB1";
        link.LF_F = "SUB1";
        link.LF_G = "SUB1";
        System.out.println("In SUB01:Before static call: " +
                link.LF_A + " " + link.LF_B + " " + link.LF_C + " " +
                link.LF_D + " " + link.LF_E + " " + link.LF_F + " " + link.LF_G);

        // Static call to SUB03 – passes three working‑storage fields
        Sub03.process(CF_D, CF_E, CF_F);

        System.out.println("In SUB01:After static call WS fields: " +
                CF_D + " " + CF_E + " " + CF_F);

        // Copy the values returned by SUB03 back into the caller's linkage fields
        link.LF_D = CF_D;
        link.LF_E = CF_E;
        link.LF_F = CF_F;

        System.out.println("In SUB01:After MOVE back to caller: " +
                link.LF_A + " " + link.LF_B + " " + link.LF_C + " " +
                link.LF_D + " " + link.LF_E + " " + link.LF_F + " " + link.LF_G);

        // Dynamic call – the program name is stored in G_PROG
        G_PROG = "SUB04"; // literal as in the COBOL source
        try {
            Class<?> clazz = Class.forName("Mainframe.ZOS.ECBAP.java." + G_PROG);
            SubProgram prog = (SubProgram) clazz.getDeclaredConstructor().newInstance();
            prog.execute(link.LF_G);
        } catch (Exception e) {
            throw new RuntimeException("Dynamic call to " + G_PROG + " failed", e);
        }

        System.out.println("In SUB01:After dynamic call: " +
                link.LF_A + " " + link.LF_B + " " + link.LF_C + " " +
                link.LF_D + " " + link.LF_E + " " + link.LF_F + " " + link.LF_G);
    }
}

/** Interface that all dynamically‑called programs must implement. */
interface SubProgram {
    void execute(String param);
}

/** Stub for the static program SUB03. */
class Sub03 {
    /** Simulates the COBOL CALL that modifies the three working‑storage fields. */
    static void process(String cfD, String cfE, String cfF) {
        // In the original COBOL the called program would set these fields.
        // Here we simply assign example values.
        cfD = "DVAL";
        cfE = "EVAL";
        cfF = "FVAL";
    }
}

/** Stub for the dynamically‑called program SUB04. */
class SUB04 implements SubProgram {
    @Override
    public void execute(String param) {
        System.out.println("SUB04 received param: " + param);
    }
}
