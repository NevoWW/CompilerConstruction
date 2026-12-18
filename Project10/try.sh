#!/bin/bash

JAVAC=javac
JAVA=java
JAVASUFFIX=javaoutput
TESTDIR=testcases

BRYLOWROOT=/users/personnel/brylow/cosc4400/Projects

if [ $# -eq 1 ]; then
        TESTS=$1
        if [ ! -e ${TESTS}.java \
                -a ! -e ${TESTDIR}/${TESTS}.java \
                -a ! -e ${BRYLOWROOT}/tests/${TESTS}.java ]; then
                echo "ERROR: Cannot find test input ${TESTS}.java"
                exit -1
        fi
else
#       TESTS="Adding AddRanges BigArgs BigNums BinarySearch BinaryTree BubbleSort Countdown DeadBeef Factorial Fibonacci HelloObject HelloWorld HelloXinu Ints LinearSearch LinkedList Math Mult OptDivShift Queens QuickSort SubRanges TreeVisitor"
        TESTS="BinarySearch BubbleSort LinearSearch QuickSort TreeVisitor BinaryTree Factorial LinkedList ManyArgs"
fi

XINUPLAYGROUND=${BRYLOWROOT}/xinu-riscv-playground-latest.tgz
XINURUNDIR=riscv-minijava
XINURUNTOOL=xinu-grade.exp
XINUSUFFIX=xinuoutput
XINUASM=program.S

MJMAIN=Main.Main

MYROOT=`pwd`


# echo "Make Clean"
# make clean
# echo "Make MiniJava Compiler"
# make

STAGEDIR=result-testmj-$(date +%F-%T.%N)

echo "Building ${STAGEDIR} for testing."
mkdir ${STAGEDIR}
chmod -R 2770 ${STAGEDIR} &>/dev/null
cd ${MYROOT}/${STAGEDIR}

echo "Copying tests: ${TESTS}"
mkdir ${TESTDIR}
for test in ${TESTS}; do
   if [ -e ${MYROOT}/${test}.java ]; then
        cp ${MYROOT}/${test}.java ${TESTDIR}/
   elif [ -e ${MYROOT}/${TESTDIR}/${test}.java ]; then
        cp ${MYROOT}/${TESTDIR}/${test}.java ${TESTDIR}/
   elif [ -e ${BRYLOWROOT}/test/${test}.java ]; then
        cp ${BRYLOWROOT}/test/${test}.java ${TESTDIR}/
   else
        echo "Arg!  Couldn't find ${test}.java anywhere!"
        exit -1
   fi
done

# Copy required Xinu.java glue class to fake Xinu API in Java.
cp ${BRYLOWROOT}/Xinu.java ${TESTDIR}/

echo "Compiling and Running MiniJava testcases in Java:"
cd ${TESTDIR}
for test in ${TESTS}; do
   echo -e "\t${test}"
   ${JAVAC} ${test}.java
   if [ $? -ne 0 ]; then
        echo "Arg!  Testcase ${test} did not compile in Java!"
        exit -3
   fi
   ${JAVA} ${test} > ${test}.${JAVASUFFIX}
   if [ $? -ne 0 ]; then
        echo "Arg!  Testcase ${test} did not run in Java!"
        exit -4
   fi
done
cd ..

echo "Staging Embedded Xinu Playground"
if [ -d ${MYROOT}/xinu/${XINURUNDIR} ]; then
        cp -R ${MYROOT}/xinu/${XINURUNDIR} .
elif [ -e ${XINUPLAYGROUND} ]; then
        tar xzf ${XINUPLAYGROUND}
else
        echo "Arg!  Could not find ${XINUPLAYGROUND}!"
        exit -2
fi

cd ${MYROOT}

echo "MJ Compile Tests:"
for test in ${TESTS}; do
   echo -e "\tCompile ${test}"
   ${JAVA} ${MJMAIN} ${MYROOT}/${TESTDIR}/${test}.java \
        ${BRYLOWROOT}/mjalloc - \
           > ${MYROOT}/${STAGEDIR}/${TESTDIR}/${test}-${XINUASM}
   if [ $? -ne 0 ]; then
        echo "Arg!  Testcase ${test} did not compile in MiniJava!"
        exit -5
   fi
done

echo "Run Tests on Xinu Backend:"

cd ${MYROOT}/${STAGEDIR}/${XINURUNDIR}
for test in ${TESTS}; do
   echo -e "\tRun ${test}"
   cp -f ${MYROOT}/${STAGEDIR}/${TESTDIR}/${test}-${XINUASM} ${XINUASM}
   make
   if [ $? -ne 0 ]; then
        echo "Arg!  Testcase ${test} did not compile in Xinu Playground!"
        exit -6
   fi
   touch empty-in.txt
   ./${XINURUNTOOL} empty-in.txt out.txt > /dev/null
   if [ $? -ne 0 ]; then
        echo "Arg!  Testcase ${test} did not run successfully on Xinu backend!"
        exit -7
   fi
   cat out.txt | sed '1d;/^===/d' > ${MYROOT}/${STAGEDIR}/${TESTDIR}/${test}.${XINUSUFFIX}
done

echo "Present Results:"
for test in ${TESTS}; do
   echo -n -e "\tResults of ${test}\t"
   diff -w ${MYROOT}/${STAGEDIR}/${TESTDIR}/${test}.${JAVASUFFIX} ${MYROOT}/${STAGEDIR}/${TESTDIR}/${test}.${XINUSUFFIX} > ${MYROOT}/${STAGEDIR}/${TESTDIR}/${test}.diff
   if [ $? -eq 0 ]; then
        echo -e "\033[32;1m[ PASSED ]\033[0m"
   else
        echo -e "\033[31;1;4m[ FAILED ]\033[0m"
#       head -20 ${MYROOT}/${STAGEDIR}/${TESTDIR}/${test}.diff
        cat ${MYROOT}/${STAGEDIR}/${TESTDIR}/${test}.diff
   fi
done



cd ${MYROOT}
if [ -n "${STAGEDIR}" -a -d "${STAGEDIR}" ]; then
        rm -Rf ${STAGEDIR}
fi