#include <riscv.h>
	.data
Fac__vtable:
	.word Fac__ComputeFac

	.text
	.align	4
	.globl	main
main:
main_framesize=4
	addi	sp,	sp,	-main_framesize
	sw	ra,	-4+main_framesize(sp)
L0:
	mv	a0,	zero
	la	a1,	Fac__vtable
	call	_new
	// Call sink
	beq	a0,	zero,	_BADPTR
L1:
	li	a1,	10
	lw	a2,	-4(a0)
	lw	a2,	0(a2)
	jalr	a2
	// Call sink
	call	_printint
	// Call sink
	mv	a0,	zero
	j	L2
L2:
	lw	ra,	-4+main_framesize(sp)
	// return from main
	addi	sp,	sp,	main_framesize
	jr	ra
	.text
	.align	4
	.globl	Fac__ComputeFac
Fac__ComputeFac:
Fac__ComputeFac_framesize=16
	addi	sp,	sp,	-Fac__ComputeFac_framesize
	sw	ra,	-16+Fac__ComputeFac_framesize(sp)
	sw	s1,	-12+Fac__ComputeFac_framesize(sp)
	sw	s2,	-8+Fac__ComputeFac_framesize(sp)
	sw	s3,	-4+Fac__ComputeFac_framesize(sp)
	mv	s3,	s4
	mv	s2,	s5
	mv	a2,	a0
L3:
	mv	a0,	zero
	li	a0,	1
	blt	a1,	a0,	L4
L5:
	mv	s1,	a1
	mv	a0,	a2
	beq	a0,	zero,	_BADPTR
L6:
	addi	a1,	a1,	-1
	lw	a2,	-4(a0)
	lw	a2,	0(a2)
	jalr	a2
	// Call sink
	mul	a0,	s1,	a0
L7:
	j	L8
L4:
	li	a0,	1
	j	L7
L8:
	mv	s5,	s2
	mv	s4,	s3
	lw	s3,	-4+Fac__ComputeFac_framesize(sp)
	lw	s2,	-8+Fac__ComputeFac_framesize(sp)
	lw	s1,	-12+Fac__ComputeFac_framesize(sp)
	lw	ra,	-16+Fac__ComputeFac_framesize(sp)
	// return from Fac__ComputeFac
	addi	sp,	sp,	Fac__ComputeFac_framesize
	jr	ra
