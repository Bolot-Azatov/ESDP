package org.test.esdp.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import org.test.esdp.model.SupportThread;

public interface SupportThreadRepository extends JpaRepository<SupportThread, Long> {

    Page<SupportThread> findByStudentIdOrderByUpdatedAtDescIdDesc(Long studentId, Pageable pageable);

    // Сначала вопросы, которые ждут ответа куратора, потом остальные по дате
    @Query(value = "select t from SupportThread t where t.curator.id = :curatorId "
            + "order by case when t.status = :first then 0 else 1 end, t.updatedAt desc, t.id desc",
            countQuery = "select count(t) from SupportThread t where t.curator.id = :curatorId")
    Page<SupportThread> findCuratorPage(@Param("curatorId") Long curatorId,
                                        @Param("first") SupportThread.ThreadStatus first,
                                        Pageable pageable);

    @Query(value = "select t from SupportThread t "
            + "order by case when t.status = :first then 0 else 1 end, t.updatedAt desc, t.id desc",
            countQuery = "select count(t) from SupportThread t")
    Page<SupportThread> findAllPage(@Param("first") SupportThread.ThreadStatus first, Pageable pageable);

    long countByCuratorIdAndStatus(Long curatorId, SupportThread.ThreadStatus status);

    long countByStatus(SupportThread.ThreadStatus status);

    List<SupportThread> findTop5ByStatusOrderByUpdatedAtDesc(SupportThread.ThreadStatus status);

    List<SupportThread> findTop5ByCuratorIdAndStatusOrderByUpdatedAtDesc(Long curatorId, SupportThread.ThreadStatus status);

    Page<SupportThread> findByStatusOrderByUpdatedAtDescIdDesc(SupportThread.ThreadStatus status, Pageable pageable);

    Page<SupportThread> findByCuratorIdAndStatusOrderByUpdatedAtDescIdDesc(Long curatorId,
                                                                          SupportThread.ThreadStatus status,
                                                                          Pageable pageable);
    long countByStudentIdAndStatus(Long studentId, SupportThread.ThreadStatus status);

    @Query("select t from SupportThread t where t.student.id = :studentId "
            + "and t.moduleItem.module.course.id = :courseId and t.status <> :closed")
    List<SupportThread> findNotClosedByStudentAndCourse(@Param("studentId") Long studentId,
                                                        @Param("courseId") Long courseId,
                                                        @Param("closed") SupportThread.ThreadStatus closed);
}
