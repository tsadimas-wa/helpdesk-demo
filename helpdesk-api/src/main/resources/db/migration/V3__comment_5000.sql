-- Το OpenAPI δέχεται σχόλια ως 5.000 χαρακτήρες.
alter table comment alter column body set data type varchar(5000);
