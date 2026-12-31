package org.komapper.quickstart

import org.komapper.core.dsl.Meta
import org.komapper.core.dsl.QueryDsl
import org.komapper.core.dsl.operator.count
import org.komapper.core.dsl.query.first
import org.komapper.jdbc.JdbcDatabase

fun main() {
    // (1) create a database instance
    val database = JdbcDatabase("jdbc:h2:mem:quickstart;DB_CLOSE_DELAY=-1")

    // (2) start transaction
    database.withTransaction {

        // (3) get an entity metamodel
        val e = Meta.employee

        // (4) create schema
        database.runQuery {
            QueryDsl.create(e)
        }

        // (5) insert multiple employees at once
        database.runQuery {
            QueryDsl.insert(e).multiple(Employee(name = "AAA"), Employee(name = "BBB"))
        }

        // (6) select all
        val employees = database.runQuery {
            QueryDsl.from(e).orderBy(e.id)
        }

        // (7) print all results
        for ((i, employee) in employees.withIndex()) {
            println("RESULT $i: $employee")
        }

        // (8) select one employee by name
        val employee = database.runQuery {
            QueryDsl.from(e).where { e.name eq "AAA" }.first()
        }

        // (9) update the employee
        val updated = database.runQuery {
            QueryDsl.update(e).single(employee.copy(name = "CCC"))
        }
        println("UPDATED: $updated")

        // (10) delete the employee
        database.runQuery {
            QueryDsl.delete(e).single(updated)
        }

        // (11) count the remaining employees
        val count = database.runQuery {
            QueryDsl.from(e).select(count())
        }
        println("COUNT: $count")
    }
}
