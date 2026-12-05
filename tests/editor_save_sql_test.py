"""Exercise the exact SQL predicate used by MainActivity.saveBoth and timestamp restoration."""
import sqlite3

db=sqlite3.connect(':memory:')
db.execute('CREATE TABLE notes(id INTEGER PRIMARY KEY, body TEXT NOT NULL, title TEXT NOT NULL, edited INTEGER NOT NULL)')
db.executemany('INSERT INTO notes VALUES(?,?,?,?)',[(1,'Original','Title',100),(2,'Other','Note',150)])
def save(id,body,title,stamp):
    return db.execute('UPDATE notes SET body=?,title=?,edited=? WHERE id=? AND (body IS NOT ? OR title IS NOT ?)',(body,title,stamp,id,body,title)).rowcount
def current(id):
    return db.execute('SELECT body,title,edited FROM notes WHERE id=?',(id,)).fetchone()
assert save(1,'Original','Title',200)==0
assert current(1)==('Original','Title',100)
assert save(1,'Edited','Title',200)==1
assert current(1)==('Edited','Title',200)
assert save(1,'Edited','Title',300)==0
assert current(1)==('Edited','Title',200)
assert save(1,'Original','Title',300)==1
assert db.execute('UPDATE notes SET edited=? WHERE id=? AND edited=?',(100,1,300)).rowcount==1
assert current(1)==('Original','Title',100)
assert db.execute('UPDATE notes SET edited=? WHERE id=? AND edited=?',(0,1,300)).rowcount==0
assert current(2)==('Other','Note',150)
assert save(99,'missing','note',500)==0
print('PASS 12 SQLite save/timestamp assertions')
