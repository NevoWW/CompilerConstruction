package Main;

import Absyn.Program;
import Assem.Instr;
import Canon.BasicBlocks;
import Canon.Canon;
import Canon.TraceSchedule;
import Parse.MiniJavaParser;
import Parse.ParseException;
import Riscv.RiscvFrame;
import Translate.DataFrag;
import Translate.Frag;
import Translate.ProcFrag;
import Translate.Translate;
import Tree.Stm;
import java.io.*;
import java.util.*;

public class Main {
    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.err.println("Usage: Main.Main (file.java | -) [allocator-cmd args...]");
            System.exit(-2);
        }

        Reader in = null;
        if (args[0].equals("-")) {
            in = new BufferedReader(new InputStreamReader(System.in));
        } else {
            try {
                in = new FileReader(args[0]);
            } catch (FileNotFoundException e) {
                System.err.println("File Not Found: " + args[0]);
                System.exit(-1);
            }
        }

        Program prog = null;
        try {
            new MiniJavaParser(in);
            prog = MiniJavaParser.Goal();
        } catch (ParseException e) {
            System.err.println(e.toString());
            System.exit(-1);
        }

        Semant.Main.checkerPhaseOne(prog, false);
        if (Semant.Main.errorCount > 0) {
            System.err.println("Semantic errors.");
            System.exit(1);
        }

        Translate t = new Translate(new RiscvFrame());
        prog.accept(t);

        StringWriter sw = new StringWriter();
        PrintWriter out = new PrintWriter(sw);
        for (Object o : t.results()) {
            Frag frag = (Frag) o;
            if (frag instanceof DataFrag) {
                out.println("DataFrag(");
                out.println(frag);
                out.println(")");
                continue;
            }

            ProcFrag pf = (ProcFrag) frag;
            LinkedList<Stm> traced = new LinkedList<>();
            if (pf.body != null) {
                LinkedList<Stm> linear = Canon.linearize(pf.body);
                BasicBlocks blocks = new BasicBlocks(linear);
                new TraceSchedule(blocks, traced);
            }
            pf.frame.procEntryExit1(traced);
            List<Instr> instrs = pf.frame.codeGen(traced);

            out.println("ProcFrag(");
            pf.frame.printFrame(out);
            for (Instr i : instrs) {
                i.output(out);
            }
            out.println(")");
        }
        out.flush();
        String asm = sw.toString();

        // No allocator given: just print the pre-allocation output.
        if (args.length == 1) {
            System.out.print(asm);
            System.out.flush();
            return;
        }

        // Otherwise run the allocator (args[1..]) and feed it our output.
        List<String> cmd = new ArrayList<>(Arrays.asList(args).subList(1, args.length));
        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.redirectOutput(ProcessBuilder.Redirect.INHERIT);
        pb.redirectError(ProcessBuilder.Redirect.INHERIT);
        Process p = pb.start();
        try (Writer w = new OutputStreamWriter(p.getOutputStream())) {
            w.write(asm);
        }
        System.exit(p.waitFor());
    }
}