
CREATE DATABASE IF NOT EXISTS swe307_project2
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE swe307_project2;

CREATE TABLE IF NOT EXISTS dept (
                                    deptno INT PRIMARY KEY,
                                    dname VARCHAR(100),
    loc VARCHAR(100)
    );

CREATE TABLE IF NOT EXISTS emp (
                                   empno INT PRIMARY KEY,
                                   ename VARCHAR(100),
    job VARCHAR(100),
    mgr INT,
    hiredate DATE,
    sal INT,
    comm INT,
    deptno INT,

    CONSTRAINT fk_mgr
    FOREIGN KEY (mgr) REFERENCES emp(empno),

    CONSTRAINT fk_deptno
    FOREIGN KEY (deptno) REFERENCES dept(deptno)
    );

CREATE TABLE IF NOT EXISTS salgrade (
                                        grade INT PRIMARY KEY,
                                        losal INT,
                                        hisal INT
);
