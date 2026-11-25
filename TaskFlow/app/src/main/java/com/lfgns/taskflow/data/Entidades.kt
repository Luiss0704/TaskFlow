package com.lfgns.taskflow.data

import androidx.room3.ColumnInfo
import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import androidx.room3.Relation

enum class EstadoTarea { PENDIENTE, COMPLETADA }

// Tabla Materias
@Entity(tableName = "materias")
data class MateriaEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_materia") val idMateria: Long = 0,
    val nombre: String,
    val docente: String,
    val categoria: String,
    @ColumnInfo(name = "color_hex") val colorHex: String
)

// Tabla Tareas. Borrado en cascada.
@Entity(
    tableName = "tareas",
    foreignKeys = [
        ForeignKey(
            entity = MateriaEntity::class,
            parentColumns = ["id_materia"],
            childColumns = ["id_materia"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("id_materia")]
)
data class TareaEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_tarea") val idTarea: Long = 0,
    @ColumnInfo(name = "id_materia") val idMateria: Long,
    val titulo: String,
    val descripcion: String,
    // Fecha en formato ISO "2026-11-20" y hora "23:59"
    @ColumnInfo(name = "fecha_limite") val fechaLimite: String,
    @ColumnInfo(name = "hora_limite") val horaLimite: String,
    val prioridad: Prioridad,
    val estado: EstadoTarea,
    @ColumnInfo(name = "recordatorio_activo") val recordatorioActivo: Boolean,
    @ColumnInfo(name = "tiempo_recordatorio") val tiempoRecordatorio: Int
)

// Relación uno a varios
data class MateriaConTareas(
    @Embedded val materia: MateriaEntity,
    @Relation(
        parentColumns = ["id_materia"],
        entityColumns = ["id_materia"]
    )
    val tareas: List<TareaEntity>
)