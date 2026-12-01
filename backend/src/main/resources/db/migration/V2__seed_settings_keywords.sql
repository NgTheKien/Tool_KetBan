-- Cài đặt mặc định (không phải dữ liệu nghiệp vụ giả)
INSERT INTO application_settings (setting_key, setting_value, updated_at) VALUES
  ('system.paused',            'false', UTC_TIMESTAMP(6)),
  ('accounts.max',             '10',    UTC_TIMESTAMP(6)),
  ('sessions.maxHours',        '12',    UTC_TIMESTAMP(6)),
  ('leads.retentionMonths',    '24',    UTC_TIMESTAMP(6)),
  ('audit.retentionDays',      '365',   UTC_TIMESTAMP(6)),
  ('monitor.minFrequencyHours','12',    UTC_TIMESTAMP(6));

-- Bộ từ khoá tìm nhóm theo yêu cầu dự án
INSERT INTO community_keywords (keyword, language, topic, created_at) VALUES
  ('Du học Trung Quốc', 'vi', 'study_abroad', UTC_TIMESTAMP(6)),
  ('Học bổng Trung Quốc', 'vi', 'scholarship', UTC_TIMESTAMP(6)),
  ('Sinh viên Việt Nam tại Trung Quốc', 'vi', 'vn_community', UTC_TIMESTAMP(6)),
  ('Du học sinh Trung Quốc', 'vi', 'study_abroad', UTC_TIMESTAMP(6)),
  ('Học tiếng Trung', 'vi', 'chinese_learning', UTC_TIMESTAMP(6)),
  ('Kinh nghiệm du học Trung Quốc', 'vi', 'study_abroad', UTC_TIMESTAMP(6)),
  ('Tuyển sinh đại học Trung Quốc', 'vi', 'admission', UTC_TIMESTAMP(6)),
  ('中国留学', 'zh', 'study_abroad', UTC_TIMESTAMP(6)),
  ('中国留学生', 'zh', 'study_abroad', UTC_TIMESTAMP(6)),
  ('越南留学生', 'zh', 'vn_community', UTC_TIMESTAMP(6)),
  ('中国奖学金', 'zh', 'scholarship', UTC_TIMESTAMP(6)),
  ('中文学习', 'zh', 'chinese_learning', UTC_TIMESTAMP(6)),
  ('汉语学习', 'zh', 'chinese_learning', UTC_TIMESTAMP(6)),
  ('留学经验', 'zh', 'study_abroad', UTC_TIMESTAMP(6)),
  ('Study in China', 'en', 'study_abroad', UTC_TIMESTAMP(6)),
  ('Chinese University Scholarships', 'en', 'scholarship', UTC_TIMESTAMP(6)),
  ('Vietnam Students in China', 'en', 'vn_community', UTC_TIMESTAMP(6)),
  ('Learn Chinese', 'en', 'chinese_learning', UTC_TIMESTAMP(6)),
  ('China International Students', 'en', 'study_abroad', UTC_TIMESTAMP(6));
