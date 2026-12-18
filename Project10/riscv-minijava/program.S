#include <riscv.h>
	.data
Runner__vtable:
	.word Runner__run

	.data
Calc__vtable:
	.word Calc__sum

	.text
	.align	4
	.globl	main
main:
main_framesize=4
	addi	sp,	sp,	-main_framesize
	sw	ra,	-4+main_framesize(sp)
L0:
	mv	a0,	zero
	la	a1,	Runner__vtable
	call	_new
	// Call sink
	beq	a0,	zero,	_BADPTR
L1:
	lw	a1,	-4(a0)
	lw	a1,	0(a1)
	jalr	a1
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
	.globl	Runner__run
Runner__run:
Runner__run_framesize=24
	addi	sp,	sp,	-Runner__run_framesize
	sw	ra,	-24+Runner__run_framesize(sp)
	sw	s1,	-20+Runner__run_framesize(sp)
	sw	s2,	-16+Runner__run_framesize(sp)
	sw	s3,	-12+Runner__run_framesize(sp)
	sw	s4,	-8+Runner__run_framesize(sp)
	sw	s5,	-4+Runner__run_framesize(sp)
	mv	s5,	s6
	mv	s4,	s7
L3:
	mv	s3,	zero
	mv	a0,	zero
	mv	a0,	zero
	la	a1,	Calc__vtable
	call	_new
	// Call sink
	mv	s3,	a0
	mv	a0,	s3
	beq	a0,	zero,	_BADPTR
L4:
	li	a1,	1
	li	a2,	2
	li	a3,	3
	li	a4,	4
	li	a5,	5
	li	a6,	6
	li	a7,	7
	li	t0,	8
	sw	t0,	0(sp) //Tree.CALL
	li	t0,	9
	sw	t0,	4(sp) //Tree.CALL
	li	t0,	10
	sw	t0,	8(sp) //Tree.CALL
	lw	t0,	-4(a0)
	lw	t0,	0(t0)
	jalr	t0
	// Call sink
	call	_printint
	// Call sink
	mv	a0,	s3
	beq	a0,	zero,	_BADPTR
L5:
	li	a1,	10
	li	a2,	9
	li	a3,	8
	li	a4,	7
	li	a5,	6
	li	a6,	5
	li	a7,	4
	li	t0,	3
	sw	t0,	0(sp) //Tree.CALL
	li	t0,	2
	sw	t0,	4(sp) //Tree.CALL
	li	t0,	1
	sw	t0,	8(sp) //Tree.CALL
	lw	t0,	-4(a0)
	lw	t0,	0(t0)
	jalr	t0
	// Call sink
	call	_printint
	// Call sink
	mv	a1,	s3
	beq	a1,	zero,	_BADPTR
L6:
	lw	a0,	-4(a1)
	lw	a0,	0(a0)
	mv	s2,	a0
	mv	s1,	a1
	mv	a0,	s3
	beq	a0,	zero,	_BADPTR
L7:
	li	a1,	1
	li	a2,	2
	li	a3,	3
	li	a4,	4
	li	a5,	5
	li	a6,	6
	li	a7,	7
	li	t0,	8
	sw	t0,	0(sp) //Tree.CALL
	li	t0,	9
	sw	t0,	4(sp) //Tree.CALL
	li	t0,	10
	sw	t0,	8(sp) //Tree.CALL
	lw	t0,	-4(a0)
	lw	t0,	0(t0)
	jalr	t0
	// Call sink
	mv	t0,	a0
	mv	a0,	s1
	li	a1,	1
	li	a2,	2
	li	a3,	3
	li	a4,	4
	li	a5,	5
	li	a6,	6
	li	a7,	7
	li	t1,	8
	sw	t1,	0(sp) //Tree.CALL
	li	t1,	9
	sw	t1,	4(sp) //Tree.CALL
	sw	t0,	8(sp) //Tree.CALL
	jalr	s2
	// Call sink
	call	_printint
	// Call sink
	mv	a0,	zero
	j	L8
L8:
	mv	s7,	s4
	mv	s6,	s5
	lw	s5,	-4+Runner__run_framesize(sp)
	lw	s4,	-8+Runner__run_framesize(sp)
	lw	s3,	-12+Runner__run_framesize(sp)
	lw	s2,	-16+Runner__run_framesize(sp)
	lw	s1,	-20+Runner__run_framesize(sp)
	lw	ra,	-24+Runner__run_framesize(sp)
	// return from Runner__run
	addi	sp,	sp,	Runner__run_framesize
	jr	ra
	.text
	.align	4
	.globl	Calc__sum
Calc__sum:
Calc__sum_framesize=0
	lw	a0,	0+Calc__sum_framesize(sp)
	lw	t0,	4+Calc__sum_framesize(sp)
	lw	t1,	8+Calc__sum_framesize(sp)
L9:
	slli	a2,	a2,	1
	add	a2,	a1,	a2
	li	a1,	3
	mul	a1,	a3,	a1
	add	a2,	a2,	a1
	slli	a1,	a4,	2
	add	a2,	a2,	a1
	li	a1,	5
	mul	a1,	a5,	a1
	add	a2,	a2,	a1
	li	a1,	6
	mul	a1,	a6,	a1
	add	a2,	a2,	a1
	li	a1,	7
	mul	a1,	a7,	a1
	add	a1,	a2,	a1
	slli	a0,	a0,	3
	add	a1,	a1,	a0
	li	a0,	9
	mul	a0,	t0,	a0
	add	a1,	a1,	a0
	li	a0,	10
	mul	a0,	t1,	a0
	add	a0,	a1,	a0
L10:
	// return from Calc__sum
	jr	ra
