/* Copyright (C) 1997-2003, Purdue Research Foundation of Purdue University.
 * All rights reserved.  */
package Translate;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import Temp.Label;
import Temp.Temp;
import Symbol.*;
import Types.CLASS;

import java.util.Iterator;


/**
 * Implements translation of abstract syntax expressions
 * into intermediate trees.
 */

/**
 * COSC 4400 - Project #7
 * Scanner accepts input from user
 * @authors [Aleksandro Zhaka, Christian Guzman ]
 * Instructor [Dennis Brylow]
 * TA-BOT:MAILTO [aleksandro.zhaka@marquette.edu, christian.guzmanrivas@marquette.edu]
 */


public class Translate implements Absyn.TreeVisitor 
{
    public Frame.Frame frame;
	
    public Translate(Frame.Frame frame) { this.frame = frame; }
	
	
    private static Tree.Exp CONST(int value)  { return new Tree.CONST(value); }
    private static Tree.Exp NAME(Label label) {	return new Tree.NAME(label); }
    private static Tree.Exp TEMP(Temp temp)   {	return new Tree.TEMP(temp); }
    private static Tree.Exp BINOP(int binop, Tree.Exp left, Tree.Exp right) 
    {   return new Tree.BINOP(binop, left, right);   }
    private static Tree.Exp MEM(Tree.Exp exp) {	return new Tree.MEM(exp); }
    private static Tree.Exp CALL(Tree.Exp func, List args) 
    {	return new Tree.CALL(func, args);   }
    private static Tree.Exp ESEQ(Tree.Stm stm, Tree.Exp exp)
    {
	if (stm == null) return exp;
	return new Tree.ESEQ(stm, exp);
    }
	
    private static Tree.Stm MOVE(Tree.Exp dst, Tree.Exp src) 
    {
	return new Tree.MOVE(dst, src);
    }
    private static Tree.Stm EXP(Tree.Exp exp) {	return new Tree.EXP(exp); }
    private static Tree.Stm JUMP(Label target) 
    {	return new Tree.JUMP(target);   }
    private static Tree.Stm CJUMP(int relop, Tree.Exp l, Tree.Exp r,
				  Label t, Label f)
    {	return new Tree.CJUMP(relop, l, r, t, f);   }
    private static Tree.Stm SEQ(Tree.Stm left, Tree.Stm right) 
    {
	if (left == null)
	    return right;
	if (right == null)
	    return left;
	return new Tree.SEQ(left, right);
    }
    private static Tree.Stm LABEL(Label label) 
    {
	return new Tree.LABEL(label);
    }
	
    private LinkedList<Frag> frags = new LinkedList<Frag>();
    public List<Frag> results() { return frags; }

    private HashMap<String, CLASS>  classEnv  = new HashMap<String, CLASS>();
    private HashMap<Symbol, Label>  methodEnv = new HashMap<Symbol, Label>();
    private HashMap<String, Label>  staticEnv = new HashMap<String, Label>();
    private HashMap<String, Label>  vtableEnv = new HashMap<String, Label>();
    private Table/*<Frame.Access> */     varEnv    = new Table/*<Frame.Access>*/();
	
    public Exp visit(Absyn.Program n)
    {
	// TODO
        for (Absyn.ClassDecl c : n.classes) {
        classEnv.put(c.name, c.checkType);

        Label vt = new Label(c.name + "__vtable");
        vtableEnv.put(c.name, vt);

        LinkedList<Label> entries = new LinkedList<Label>();
        for (Absyn.MethodDecl m : c.methods) {
            Label methodLabel = new Label(c.name + "__" + m.name);
            entries.add(methodLabel);
            methodEnv.put(Symbol.symbol(c.name + "__" + m.name), methodLabel);
        }
        frags.add(new DataFrag(frame.record(vt, entries)));
    }


        for (Absyn.ClassDecl c : n.classes) {
            c.accept(this);
        }
	return new Nx(null);
    }
    
    private String currentClass;
    public Exp visit(Absyn.ClassDecl c) 
    {
	// TODO
        currentClass = c.name;

        for (Absyn.MethodDecl m : c.methods)
            m.accept(this);
	return new Nx(null);
    }

    public Exp visit(Absyn.ThreadDecl c) 
    {
	// TODO
        currentClass = c.name;
        for (Absyn.MethodDecl m : c.methods)
            m.accept(this);
	return new Nx(null);
    }

    public Exp visit(Absyn.MethodDecl m) 
    {
	// TODO
        Tree.Stm body = null;
        String full = currentClass + "__" + m.name;
        // Label name = methodEnv.get(Symbol.symbol(full));
        // methodEnv.put(Symbol.symbol(m.name), name);

        Frame.Frame saved = frame;
        String frameName = m.name.equals("main") ? "main" : full;
        frame = saved.newFrame(Symbol.symbol(frameName));
        varEnv.beginScope();
        varEnv.put(Symbol.symbol("this"), frame.allocFormal());
        for (Absyn.Formal f : m.params) {
            body = SEQ(body, f.accept(this).unNx());
        }


        for (Absyn.VarDecl v : m.locals) {
            body = SEQ(body, v.accept(this).unNx());
        }


        for (Absyn.Stmt s : m.stmts) {
            body = SEQ(body, s.accept(this).unNx());
        }

        if (m.returnVal != null) {
            Tree.Exp ret = m.returnVal.accept(this).unEx();
            body = SEQ(body, MOVE(TEMP(frame.RV()), ret));
        }
        varEnv.endScope();
        frags.add(new ProcFrag(body, frame));
        frame=saved;
        return new Nx(null);
    }

    public Exp visit(Absyn.VoidDecl m) 
    {
	// TODO
	return new Nx(null);
    }

    public Exp visit(Absyn.Formal f) 
    {
	// TODO
        Frame.Access a = frame.allocFormal();
        varEnv.put(Symbol.symbol(f.name), a);
	return new Nx(null);
    }

    public Exp visit(Absyn.VarDecl v) 
    {
	// TODO
        Frame.Access a = frame.allocLocal();
        varEnv.put(Symbol.symbol(v.name), a);
        if (v.init != null) {
        return new Nx(
            MOVE(a.exp(frame), v.init.accept(this).unEx())
        );
    } else {
        return new Nx(
            MOVE(a.exp(frame), CONST(0))
        );
    }
    }
    

    public Exp visit(Absyn.BooleanType  t)   { return new Nx(null); }
    public Exp visit(Absyn.IntegerType  t)   { return new Nx(null); }
    public Exp visit(Absyn.ArrayType t)      { return new Nx(null); }
    public Exp visit(Absyn.IdentifierType t) { return new Nx(null); }

    public Exp visit(Absyn.AssignStmt s) 
    {
	// TODO
        Tree.Exp dst = s.lhs.accept(this).unEx();
        Tree.Exp src = s.rhs.accept(this).unEx();
        return new Nx(MOVE(dst, src));

    }
	
    public Exp visit(Absyn.BlockStmt b)
    {
	// TODO
    Tree.Stm result = null;
    for (Absyn.Stmt s : b.stmts) {
       result = SEQ(result, s.accept(this).unNx());
    }
	return new Nx(result);
    }

    public Exp visit(Absyn.IfStmt s)
    {
	// TODO
        // Exp cond = s.test.accept(this);
        // Exp t = s.thenStm.accept(this);
        
        // if(s.elseStm == null) {
        //     Label then = new Label();
        //     Label done = new Label();
        //     return new Nx(SEQ(SEQ(cond.unCx(then, done), SEQ(SEQ(LABEL(then), t.unNx()), JUMP(done))),LABEL(done)));
        // }

        // Exp f = s.elseStm.accept(this);
        // return new IfThenElseExp(cond, t, f);

        Exp cond = s.test.accept(this);  
        Label t = new Label();
        Label f = new Label();
        Tree.Stm thenS = s.thenStm.accept(this).unNx();
        if (s.elseStm == null) {
            return new Nx(
            SEQ(cond.unCx(t, f),
                SEQ(LABEL(t),
                    SEQ(thenS, LABEL(f)))));
        }

        Label join = new Label();
        Tree.Stm elseS = s.elseStm.accept(this).unNx();

        return new Nx(SEQ(cond.unCx(t, f),
                    SEQ(LABEL(t), SEQ(thenS, SEQ(JUMP(join),
                    SEQ(LABEL(f), SEQ(elseS, LABEL(join))))))));
    }

    public Exp visit(Absyn.WhileStmt s)
    {
	// TODO
        Label test = new Label();
        Exp cond = s.test.accept(this);
        Label body = new Label();
        Label done = new Label();
        Tree.Stm t = s.body.accept(this).unNx();
        return new Nx(SEQ(SEQ(SEQ(LABEL(test),
                                    cond.unCx(body, done)),
                                SEQ(SEQ(LABEL(body),
                                        t
                                        ),
                                    JUMP(test))),
                        LABEL(done)));
                                    
    }

    private Exp Ex(int op, Absyn.BinOpExpr e) 
    {
        Exp e1 = e.e1.accept(this);
		Exp e2 = e.e2.accept(this);
		return new Ex(BINOP(op, e1.unEx(), e2.unEx()));
    }

    public Exp visit(Absyn.AddExpr e) {
    //  return Ex(Tree.BINOP.PLUS, e); 
        Exp left = e.Expr1.accept(this);
        Exp right = e.Expr2.accept(this);

        return new Ex(
            BINOP(Tree.BINOP.PLUS, left.unEx(), right.unEx())
        );
    }
    public Exp visit(Absyn.DivExpr e) {
        //  return Ex(Tree.BINOP.DIV, e);
        Exp left = e.Expr1.accept(this);
        Exp right = e.Expr2.accept(this);

        return new Ex(
            BINOP(Tree.BINOP.DIV, left.unEx(), right.unEx())
        );        
    }
    public Exp visit(Absyn.MulExpr e) {
        //  return Ex(Tree.BINOP.MUL, e);
        Exp left = e.Expr1.accept(this);
        Exp right = e.Expr2.accept(this);

        return new Ex(
            BINOP(Tree.BINOP.MUL, left.unEx(), right.unEx())
        );        
    }
    public Exp visit(Absyn.SubExpr e) { 
        //  return Ex(Tree.BINOP.MINUS, e);
        Exp left = e.Expr1.accept(this);
        Exp right = e.Expr2.accept(this);

        return new Ex(
            BINOP(Tree.BINOP.MINUS, left.unEx(), right.unEx())
        );        
    }

    public Exp visit(Absyn.NegExpr e)
    {
	return new Ex(BINOP(Tree.BINOP.MINUS, 
			    CONST(0), e.Expr1.accept(this).unEx()));
    }

    public Exp visit(Absyn.AndExpr e) 
    {
        // Exp e1 = e.Expr1.accept(this);
        // Exp e2 = e.Expr2.accept(this);
        // Short-circuit Boolean AND, with false == 0.
        // return new IfThenElseExp(e1, e2, new Ex(CONST(0)));
        Exp e1 = e.Expr1.accept(this);
        Label z = new Label();          // created now, between the operands
        Exp e2 = e.Expr2.accept(this);
        return new Exp() {
            Tree.Stm unCx(Label t, Label f) {
                return SEQ(e1.unCx(z, f), SEQ(LABEL(z), e2.unCx(t, f)));
            }
            Tree.Exp unEx() { return new IfThenElseExp(e1, e2, new Ex(CONST(0))).unEx(); }
            Tree.Stm unNx() { return new IfThenElseExp(e1, e2, new Ex(CONST(0))).unNx(); }
        };
    }

    public Exp visit(Absyn.OrExpr e)
    {
	// TODO
	    Exp e1 = e.Expr1.accept(this);
        Exp e2 = e.Expr2.accept(this);
        // return new IfThenElseExp(e1, new Ex(CONST(1)), e2);

Label z = new Label();

return new Exp() {
    Tree.Stm unCx(Label t, Label f) {
        return SEQ(
            e1.unCx(t, z),
            SEQ(LABEL(z), e2.unCx(t, f))
        );
    }

    Tree.Exp unEx() {
        return new IfThenElseExp(
            e1,
            new Ex(CONST(1)),
            e2).unEx();
    }

    Tree.Stm unNx() {
        return EXP(unEx());
    }
};
    }

    private Exp RelCx(int op, Absyn.BinOpExpr e)
    {
        Exp e1 = e.e1.accept(this);
	Exp e2 = e.e2.accept(this);
	return new RelCx(op, e1.unEx(), e2.unEx());
    }

    public Exp visit(Absyn.GreaterExpr e)  { 
        // return RelCx(Tree.CJUMP.GT, e); 
        Exp e1 = e.Expr1.accept(this);
        Exp e2 = e.Expr2.accept(this);
        return new RelCx(Tree.CJUMP.GT, e1.unEx(), e2.unEx());
    }
    public Exp visit(Absyn.LesserExpr e)   { 
        // return RelCx(Tree.CJUMP.LT, e); 
        Exp e1 = e.Expr1.accept(this);
        Exp e2 = e.Expr2.accept(this);
        return new RelCx(Tree.CJUMP.LT, e1.unEx(), e2.unEx());
    }
    public Exp visit(Absyn.EqualExpr e)    { 
        // return RelCx(Tree.CJUMP.EQ, e); 
        Exp e1 = e.Expr1.accept(this);
        Exp e2 = e.Expr2.accept(this);
        return new RelCx(Tree.CJUMP.EQ, e1.unEx(), e2.unEx());
    }
    public Exp visit(Absyn.NotEqExpr e)    { 
        // return RelCx(Tree.CJUMP.NE, e); 
        Exp e1 = e.Expr1.accept(this);
        Exp e2 = e.Expr2.accept(this);
        return new RelCx(Tree.CJUMP.NE, e1.unEx(), e2.unEx());
    }

    public Exp visit(Absyn.NotExpr e)
    {
        Exp inner = e.Expr1.accept(this);
        // return new IfThenElseExp(exp, new Ex(CONST(0)), new Ex(CONST(1)));
        // return new Ex(BINOP(Tree.BINOP.BITXOR, exp.unEx(), CONST(1)));

        return new Exp() {
            Tree.Exp unEx() {
                return BINOP(Tree.BINOP.BITXOR, inner.unEx(), CONST(1));
            }
            Tree.Stm unNx() {
                return inner.unNx();
            }
            Tree.Stm unCx(Label t, Label f) {
                return inner.unCx(f, t);
            }
        };
    }

    public Exp visit(Absyn.NewArrayExpr e) 
    {
	// TODO
        Iterator<Absyn.Expr> it = e.dim.iterator();
        Exp exp = (it.next()).accept(this);
        while (it.hasNext()){
            if(it.next() != null) throw new Error();
        }
        LinkedList<Tree.Exp> args = new LinkedList<Tree.Exp>();
        Temp size = new Temp();
        args.add(TEMP(size));
        args.add(TEMP(size));
	    return new Ex(ESEQ(MOVE(TEMP(size), exp.unEx()), CALL(NAME(new Label("_new")), args)));
    }

    public Exp visit(Absyn.XinuCallStmt s)
    {
	// TODO
        LinkedList<Tree.Exp> args = new LinkedList<Tree.Exp>();
        for (Absyn.Expr a : s.args) {
            args.add(a.accept(this).unEx());
        }
        return new Nx(EXP(CALL(NAME(new Label("_" + s.method)), args)));
    }

    public Exp visit(Absyn.XinuCallExpr e)
    {
	// TODO
	LinkedList<Tree.Exp> args = new LinkedList<Tree.Exp>();
        for (Absyn.Expr a : e.args) {
            args.add(a.accept(this).unEx());
        }
        return new Ex(CALL(NAME(new Label("_" + e.method)), args));
    }

    public Exp visit(Absyn.CallExpr e) 
    {
	// TODO
        // Tree.Exp obj = e.target.accept(this).unEx();

        // LinkedList<Tree.Exp> rest = new LinkedList<Tree.Exp>();
        // for (Absyn.Expr a : e.args)
        //     rest.add(a.accept(this).unEx());      // args allocate first

        // Label ok = new Label();
        // Temp r = new Temp();
        // LinkedList<Tree.Exp> args = new LinkedList<Tree.Exp>();
        // args.add(TEMP(r));
        // args.addAll(rest);

        // int index = e.typeIndex;
        // int w = frame.wordSize();
        // Tree.Exp vtable = MEM(BINOP(Tree.BINOP.PLUS, TEMP(r), CONST(-w)));
        // Tree.Exp fn = MEM(BINOP(Tree.BINOP.PLUS, vtable, CONST(index * w)));
        // return new Ex(ESEQ(
        // SEQ(MOVE(TEMP(r), obj),
        // SEQ(CJUMP(Tree.CJUMP.EQ, TEMP(r), CONST(0), frame.badPtr(), ok),
        //     LABEL(ok))),
        // CALL(fn, args)));

        Temp r = new Temp();
        Tree.Exp obj = e.target.accept(this).unEx();
        Label ok = new Label();
        Tree.Stm stm = SEQ(MOVE(TEMP(r), obj),
                        SEQ(CJUMP(Tree.CJUMP.EQ, TEMP(r), CONST(0), frame.badPtr(), ok),
                            LABEL(ok)));
 

        LinkedList<Tree.Exp> args = new LinkedList<Tree.Exp>();
        args.add(TEMP(r));

        for (Absyn.Expr a : e.args) {
            args.add(a.accept(this).unEx());
        }

        int index = e.typeIndex;
        int w = frame.wordSize();

        Tree.Exp vtable =
            MEM(BINOP(Tree.BINOP.PLUS, TEMP(r), CONST(-w)));

        Tree.Exp fn =
            MEM(BINOP(Tree.BINOP.PLUS, vtable, CONST(index * w)));

        return new Ex(ESEQ(stm, CALL(fn, args)));
    }

    public Exp visit(Absyn.FalseExpr e)
    {   return new Ex(CONST(0));  }

    public Exp visit(Absyn.IntegerLiteral e)    
    {   return new Ex(CONST(e.value));   }

    public Exp visit(Absyn.NullExpr e)
    {   return new Ex(CONST(0));   }

    public Exp visit (Absyn.NewObjectExpr e) 
    {
    	// TODO
    String cname = ((Types.OBJECT) e.type2).myClass.name;
    CLASS cl = classEnv.get(cname);
    int numFields = 0;
    for (Types.FIELD f : cl.instance.fields) numFields++;

    LinkedList<Tree.Exp> args = new LinkedList<Tree.Exp>();
    args.add(CONST(numFields));
    args.add(NAME(vtableEnv.get(cname)));
    return new Ex(CALL(NAME(new Label("_new")), args));
    }
    
    private HashMap<String, Label> strings = new HashMap<String, Label>();

    public Exp visit(Absyn.StringLiteral e) 
    {
	String result = e.value.intern();
	Label lab = strings.get(result);
	if (lab != null) return new Ex(NAME(lab));
	lab = new Label();
	strings.put(result, lab);
	
	DataFrag frag = new DataFrag(frame.string(lab, result.intern()));
	frags.add(frag);
	return new Ex(NAME(lab));
    }

    public Exp visit(Absyn.ThisExpr e) 
    {
    	// TODO
	     Frame.Access a = (Frame.Access) varEnv.get(Symbol.symbol("this"));  // check e's field name
        return new Ex(a.exp(frame));
    }
    
    public Exp visit(Absyn.TrueExpr e)
    {   return new Ex(CONST(1));   }

    public Exp visit(Absyn.FieldExpr e) 
    {
    	int index		= e.typeIndex;
        Temp result	= new Temp();
        Tree.Exp exp	= e.target.accept(this).unEx();
        Label	bad		= frame.badPtr();
        Label	ok  	= new Label();
        return new Ex(ESEQ(SEQ(MOVE(TEMP(result), exp),
            CJUMP(Tree.CJUMP.EQ, TEMP(result), CONST(0),bad,ok)),
            ESEQ(LABEL(ok), MEM(BINOP(Tree.BINOP.PLUS, TEMP(result), CONST(index * frame.wordSize()))))));

    }

    public Exp visit(Absyn.IdentifierExpr e) 
    {
    	// TODO
	     Frame.Access a = (Frame.Access) varEnv.get(Symbol.symbol(e.id));
        if (a != null)
        return new Ex(a.exp(frame));

    // Not a local or formal, so it's a field of "this"
    Frame.Access self = (Frame.Access) varEnv.get(Symbol.symbol("this"));
    int index = 0;
    boolean found = false;
    for (Types.FIELD f : classEnv.get(currentClass).instance.fields) {
        if (f.name.toString().equals(e.id)) { found = true; break; }
        index++;
    }
    Temp r = new Temp();
    Label ok = new Label();
    return new Ex(ESEQ(
        SEQ(MOVE(TEMP(r), self.exp(frame)),
            CJUMP(Tree.CJUMP.EQ, TEMP(r), CONST(0), frame.badPtr(), ok)),
        ESEQ(LABEL(ok),
             MEM(BINOP(Tree.BINOP.PLUS, TEMP(r),
                       CONST(index * frame.wordSize()))))));
    }

    public Exp visit(Absyn.ArrayExpr e)
    {
    	// TODO
        Temp a = new Temp();
        Tree.Exp obj = e.target.accept(this).unEx();
        Temp b = new Temp();
        Tree.Exp index = e.index.accept(this).unEx();
        int w = frame.wordSize();

        Label L1 = new Label(); Label L2 = new Label(); Label L3 = new Label();
    	LinkedList<Tree.Exp> args = new LinkedList<Tree.Exp>();
        args.add(TEMP(a));

        Tree.Exp vtable = MEM(BINOP(Tree.BINOP.PLUS, TEMP(a), CONST(-w)));
        Tree.Exp fn = MEM(BINOP(Tree.BINOP.PLUS, vtable, BINOP(Tree.BINOP.MUL, index, CONST(w))));
        // return new Ex(CALL(fn, args));
        return new Ex(ESEQ(
        SEQ(MOVE(TEMP(a), obj),
            SEQ(MOVE(TEMP(b), index), 
                SEQ(CJUMP(Tree.CJUMP.EQ, TEMP(a), CONST(0), frame.badPtr(), L1),
                    SEQ(LABEL(L1),
                        SEQ(CJUMP(Tree.CJUMP.LT, TEMP(b), CONST(0), frame.badSub(), L2),
                            SEQ(LABEL(L2),
                                CJUMP(Tree.CJUMP.GE, TEMP(b), vtable, frame.badSub(), L3)
                                    )))))),
        ESEQ(LABEL(L3),
            MEM(BINOP(Tree.BINOP.PLUS, TEMP(a), BINOP(Tree.BINOP.MUL, TEMP(b), CONST(w)))))));
    }
}
