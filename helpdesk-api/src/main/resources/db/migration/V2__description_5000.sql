-- FR-10: η περιγραφή έχει ως 5.000 χαρακτήρες. Το V1 έχει ήδη τρέξει σε βάσεις, άρα δεν αλλάζει: νέο migration.
alter table ticket alter column description set data type varchar(5000);
