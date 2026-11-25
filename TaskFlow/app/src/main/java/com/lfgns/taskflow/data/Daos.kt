package com.lfgns.taskflow.data

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MateriaDao {
    @Insert
    suspend fun insertar(materia: MateriaEntity): Long

    @Update
    suspend fun actualizar(materia: MateriaEntity)

    @Delete
    suspend fun eliminar(materia: MateriaEntity)

    @Query("DELETE FROM materias WHERE id_materia IN (:ids)")
    suspend fun eliminarPorIds(ids: List<Long>)

    @Query("UPDATE materias SET categoria = :nueva WHERE categoria = :anterior")
    suspend fun reasignarCategoria(anterior: String, nueva: String)

    @Query("UPDATE materias SET color_hex = :nuevo WHERE color_hex = :anterior")
    suspend fun reasignarColor(anterior: String, nuevo: String)

    @Transaction
    @Query("SELECT * FROM materias ORDER BY nombre")
    fun observarMateriasConTareas(): Flow<List<MateriaConTareas>>

    @Query("SELECT * FROM materias ORDER BY nombre")
    fun observarTodas(): Flow<List<MateriaEntity>>

    @Query("SELECT * FROM materias WHERE id_materia = :idMateria")
    fun observarMateria(idMateria: Long): Flow<MateriaEntity?>
}

@Dao
interface TareaDao {
    @Insert
    suspend fun insertar(tarea: TareaEntity): Long

    @Update
    suspend fun actualizar(tarea: TareaEntity)

    @Delete
    suspend fun eliminar(tarea: TareaEntity)

    @Query("UPDATE tareas SET estado = :estado WHERE id_tarea = :idTarea")
    suspend fun cambiarEstado(idTarea: Long, estado: EstadoTarea)

    @Query("SELECT * FROM tareas WHERE recordatorio_activo = 1 AND estado = :estado")
    suspend fun obtenerConRecordatorio(estado: EstadoTarea): List<TareaEntity>

    @Query("SELECT * FROM tareas ORDER BY fecha_limite, hora_limite")
    fun observarTodas(): Flow<List<TareaEntity>>

    @Query(
        "SELECT * FROM tareas WHERE id_materia = :idMateria " +
                "ORDER BY fecha_limite, hora_limite"
    )
    fun observarPorMateria(idMateria: Long): Flow<List<TareaEntity>>
}