package com.attendance.mapper;

import com.attendance.entity.AttRecord;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;
import java.util.Map;

@Mapper
public interface AttRecordMapper extends BaseMapper<AttRecord> {
    @Select("SELECT DATE_FORMAT(clock_time, '%Y-%m') as month, COUNT(*) as total, " +
            "SUM(CASE WHEN att_status=1 AND clock_type IN (1,2) THEN 1 ELSE 0 END) as normal, " +
            "SUM(CASE WHEN att_status=2 THEN 1 ELSE 0 END) as late, " +
            "SUM(CASE WHEN att_status=3 THEN 1 ELSE 0 END) as absent, " +
            "SUM(CASE WHEN att_status=4 THEN 1 ELSE 0 END) as early, " +
            "SUM(CASE WHEN clock_type=3 THEN 1 ELSE 0 END) as external " +
            "FROM att_record WHERE job_no = #{jobNo} AND DATE_FORMAT(clock_time, '%Y-%m') = #{month} " +
            "GROUP BY month")
    List<Map<String, Object>> selectMonthlyReportByJobNo(String jobNo, String month);
}
