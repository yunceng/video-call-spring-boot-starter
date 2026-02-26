-- V1.0.0__init_video_call_tables.sql

-- 通话会话表
CREATE TABLE IF NOT EXISTS video_call_session (
                                                  id VARCHAR(64) PRIMARY KEY,
                                                  caller_id VARCHAR(128) NOT NULL,
                                                  caller_name VARCHAR(64),
                                                  callee_id VARCHAR(128) NOT NULL,
                                                  callee_name VARCHAR(64),
                                                  call_type VARCHAR(32) NOT NULL DEFAULT 'VIDEO',
                                                  status VARCHAR(32) NOT NULL DEFAULT 'INITIATED',
                                                  offer_sdp TEXT,
                                                  answer_sdp TEXT,
                                                  start_time TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                                  answer_time TIMESTAMP WITH TIME ZONE,
                                                  end_time TIMESTAMP WITH TIME ZONE,
                                                  duration_seconds INTEGER DEFAULT 0,
                                                  recording_url VARCHAR(512),
                                                  metadata JSONB,
                                                  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
                                                  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 通话记录表（用于统计和历史查询）
CREATE TABLE IF NOT EXISTS video_call_record (
                                                 id BIGSERIAL PRIMARY KEY,
                                                 session_id VARCHAR(128) NOT NULL,
                                                 caller_id VARCHAR(128) NOT NULL,
                                                 caller_name VARCHAR(64),
                                                 callee_id VARCHAR(128) NOT NULL,
                                                 callee_name VARCHAR(64),
                                                 call_type VARCHAR(32) NOT NULL,
                                                 status VARCHAR(32) NOT NULL,
                                                 start_time TIMESTAMP WITH TIME ZONE NOT NULL,
                                                 end_time TIMESTAMP WITH TIME ZONE,
                                                 duration_seconds INTEGER DEFAULT 0,
                                                 is_recorded BOOLEAN DEFAULT FALSE,
                                                 recording_url VARCHAR(512),
                                                 end_reason VARCHAR(64),
                                                 created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 用户在线状态表
CREATE TABLE IF NOT EXISTS video_call_user_presence (
                                                        user_id VARCHAR(32) PRIMARY KEY,
                                                        user_name VARCHAR(64),
                                                        status VARCHAR(32) NOT NULL DEFAULT 'OFFLINE',
                                                        session_id VARCHAR(128),
                                                        device_type VARCHAR(64),
                                                        ip_address VARCHAR(64),
                                                        last_seen TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
                                                        current_call_id VARCHAR(64),
                                                        created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
                                                        updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 索引
CREATE INDEX IF NOT EXISTS idx_call_session_caller_id ON video_call_session(caller_id);
CREATE INDEX IF NOT EXISTS idx_call_session_callee_id ON video_call_session(callee_id);
CREATE INDEX IF NOT EXISTS idx_call_session_status ON video_call_session(status);
CREATE INDEX IF NOT EXISTS idx_call_session_start_time ON video_call_session(start_time);

CREATE INDEX IF NOT EXISTS idx_call_record_caller_id ON video_call_record(caller_id);
CREATE INDEX IF NOT EXISTS idx_call_record_callee_id ON video_call_record(callee_id);
CREATE INDEX IF NOT EXISTS idx_call_record_start_time ON video_call_record(start_time);

CREATE INDEX IF NOT EXISTS idx_user_presence_status ON video_call_user_presence(status);
CREATE INDEX IF NOT EXISTS idx_user_presence_last_seen ON video_call_user_presence(last_seen);