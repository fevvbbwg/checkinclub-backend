--
-- PostgreSQL database dump
--

-- Dumped from database version 14.18 (Homebrew)
-- Dumped by pg_dump version 14.18 (Homebrew)

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: actions; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.actions (
    completion_rate numeric(5,2),
    consecutive_failures integer,
    current_streak integer,
    difficulty_level integer,
    sequence_order integer,
    successful_checkins integer,
    total_checkins integer,
    action_id bigint NOT NULL,
    candidate_group_id bigint,
    created_at timestamp(6) without time zone,
    goal_id bigint NOT NULL,
    next_checkin_due timestamp(6) without time zone,
    replaced_action_id bigint,
    updated_at timestamp(6) without time zone,
    user_id bigint NOT NULL,
    action_kind character varying(20) NOT NULL,
    status character varying(20) NOT NULL,
    verification_method character varying(30) NOT NULL,
    milestone_name character varying(100),
    title character varying(200) NOT NULL,
    description text,
    rationale text,
    recurrence_rule text,
    verification_guide text,
    estimated_minutes integer,
    CONSTRAINT actions_action_kind_check CHECK (((action_kind)::text = ANY (ARRAY[('EXECUTION'::character varying)::text, ('MEASUREMENT'::character varying)::text]))),
    CONSTRAINT actions_status_check CHECK (((status)::text = ANY (ARRAY[('ACTIVE'::character varying)::text, ('PAUSED'::character varying)::text, ('COMPLETED'::character varying)::text, ('REPLACED'::character varying)::text, ('CANDIDATE'::character varying)::text])))
);


--
-- Name: actions_action_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.actions_action_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: actions_action_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.actions_action_id_seq OWNED BY public.actions.action_id;


--
-- Name: admin_console_records; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.admin_console_records (
    record_id bigint NOT NULL,
    record_type character varying(40) NOT NULL,
    title character varying(250) NOT NULL,
    content text,
    status character varying(40) DEFAULT 'OPEN'::character varying NOT NULL,
    priority character varying(20) DEFAULT 'NORMAL'::character varying NOT NULL,
    assignee character varying(120),
    related_id bigint,
    actor_name character varying(120),
    metadata text,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL
);


--
-- Name: admin_console_records_record_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.admin_console_records_record_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: admin_console_records_record_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.admin_console_records_record_id_seq OWNED BY public.admin_console_records.record_id;


--
-- Name: ai_design_histories; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ai_design_histories (
    completion_rate_at_time integer,
    effectiveness_rate integer,
    version integer NOT NULL,
    was_effective boolean,
    created_at timestamp(6) without time zone,
    goal_id bigint NOT NULL,
    history_id bigint NOT NULL,
    updated_at timestamp(6) without time zone,
    user_id bigint NOT NULL,
    design_type character varying(20),
    design_reason text,
    failure_summary text,
    ai_output jsonb,
    context_snapshot jsonb
);


--
-- Name: ai_design_histories_history_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.ai_design_histories_history_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: ai_design_histories_history_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.ai_design_histories_history_id_seq OWNED BY public.ai_design_histories.history_id;


--
-- Name: ai_event_log; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ai_event_log (
    event_id bigint NOT NULL,
    user_id bigint NOT NULL,
    purpose character varying(30) NOT NULL,
    prompt_version character varying(40) NOT NULL,
    input_text text,
    context_lines jsonb,
    used_memory_ids jsonb,
    output_text text,
    latency_ms integer,
    related_type character varying(30),
    related_id bigint,
    training_consent boolean DEFAULT false NOT NULL,
    outcome character varying(20),
    outcome_at timestamp without time zone,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL
);


--
-- Name: ai_event_log_event_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.ai_event_log_event_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: ai_event_log_event_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.ai_event_log_event_id_seq OWNED BY public.ai_event_log.event_id;


--
-- Name: ai_feedback; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ai_feedback (
    feedback_id bigint NOT NULL,
    user_id bigint NOT NULL,
    event_id bigint,
    memory_id bigint,
    verdict character varying(30) NOT NULL,
    reason character varying(200),
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL
);


--
-- Name: ai_feedback_feedback_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.ai_feedback_feedback_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: ai_feedback_feedback_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.ai_feedback_feedback_id_seq OWNED BY public.ai_feedback.feedback_id;


--
-- Name: ai_interventions; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ai_interventions (
    recommendations_count integer,
    was_successful boolean,
    created_at timestamp(6) without time zone,
    intervention_id bigint NOT NULL,
    updated_at timestamp(6) without time zone,
    user_id bigint NOT NULL,
    user_response character varying(20),
    analysis_content text,
    intervention_type character varying(255) NOT NULL,
    trigger_reason text NOT NULL,
    CONSTRAINT ai_interventions_intervention_type_check CHECK (((intervention_type)::text = ANY (ARRAY[('RACE_COURSE_REDESIGN'::character varying)::text, ('RECOVERY_MODE'::character varying)::text, ('MORNING_BRIEFING'::character varying)::text, ('PIT_STOP_WARNING'::character varying)::text, ('FAILURE_PATTERN'::character varying)::text])))
);


--
-- Name: ai_interventions_intervention_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.ai_interventions_intervention_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: ai_interventions_intervention_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.ai_interventions_intervention_id_seq OWNED BY public.ai_interventions.intervention_id;


--
-- Name: ai_recommendations; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ai_recommendations (
    expected_success_rate numeric(5,2),
    created_action_id bigint,
    created_at timestamp(6) without time zone,
    created_goal_id bigint,
    intervention_id bigint NOT NULL,
    original_action_id bigint,
    original_goal_id bigint,
    recommendation_id bigint NOT NULL,
    updated_at timestamp(6) without time zone,
    user_id bigint NOT NULL,
    status character varying(20) NOT NULL,
    recommended_recurrence_rule character varying(50),
    recommended_title character varying(200) NOT NULL,
    ai_reasoning text,
    recommended_description text
);


--
-- Name: ai_recommendations_recommendation_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.ai_recommendations_recommendation_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: ai_recommendations_recommendation_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.ai_recommendations_recommendation_id_seq OWNED BY public.ai_recommendations.recommendation_id;


--
-- Name: aichat_message; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.aichat_message (
    created_at timestamp(6) without time zone,
    id bigint NOT NULL,
    session_id bigint,
    content text,
    quick_replies_json text,
    role character varying(255)
);


--
-- Name: aichat_message_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.aichat_message_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: aichat_message_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.aichat_message_id_seq OWNED BY public.aichat_message.id;


--
-- Name: aichat_session; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.aichat_session (
    active boolean,
    created_at timestamp(6) without time zone,
    id bigint NOT NULL,
    updated_at timestamp(6) without time zone,
    user_id bigint,
    title character varying(255)
);


--
-- Name: aichat_session_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.aichat_session_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: aichat_session_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.aichat_session_id_seq OWNED BY public.aichat_session.id;


--
-- Name: calendar_connection; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.calendar_connection (
    calendar_connection_id bigint NOT NULL,
    user_id bigint NOT NULL,
    provider character varying(20) DEFAULT 'GOOGLE'::character varying NOT NULL,
    google_email character varying(255),
    refresh_token text NOT NULL,
    last_synced_at timestamp without time zone,
    status character varying(20) DEFAULT 'ACTIVE'::character varying NOT NULL,
    created_at timestamp without time zone,
    updated_at timestamp without time zone,
    google_subject character varying(255),
    connection_version character varying(36) DEFAULT md5(((random())::text || (clock_timestamp())::text)) NOT NULL,
    account_version character varying(36) DEFAULT md5(((random())::text || (clock_timestamp())::text)) NOT NULL,
    write_granted boolean DEFAULT false NOT NULL,
    auto_register_enabled boolean DEFAULT false NOT NULL,
    app_calendar_id character varying(255),
    calendar_creation_started boolean DEFAULT false NOT NULL,
    last_sync_attempt_at timestamp with time zone,
    sync_lease_until timestamp with time zone,
    export_lease_until timestamp with time zone,
    latest_summary jsonb
);


--
-- Name: calendar_connection_calendar_connection_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.calendar_connection_calendar_connection_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: calendar_connection_calendar_connection_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.calendar_connection_calendar_connection_id_seq OWNED BY public.calendar_connection.calendar_connection_id;


--
-- Name: calendar_oauth_request; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.calendar_oauth_request (
    nonce character varying(36) NOT NULL,
    user_id bigint NOT NULL,
    code_verifier text NOT NULL,
    expires_at timestamp with time zone NOT NULL,
    allow_writes boolean DEFAULT false NOT NULL
);


--
-- Name: calendar_schedule; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.calendar_schedule (
    id bigint NOT NULL,
    action_id bigint NOT NULL,
    starts_at timestamp with time zone NOT NULL,
    ends_at timestamp with time zone NOT NULL,
    event_id character varying(40) NOT NULL,
    calendar_id character varying(255),
    account_version character varying(255),
    status character varying(20) DEFAULT 'DRAFT'::character varying NOT NULL,
    desired_present boolean DEFAULT true NOT NULL,
    revision integer DEFAULT 0 NOT NULL,
    attempt_count integer DEFAULT 0 NOT NULL,
    next_attempt_at timestamp with time zone,
    lease_until timestamp with time zone,
    lease_token character varying(255),
    last_error character varying(200),
    created_at timestamp without time zone,
    updated_at timestamp without time zone,
    CONSTRAINT calendar_schedule_check CHECK ((ends_at > starts_at))
);


--
-- Name: calendar_schedule_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.calendar_schedule_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: calendar_schedule_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.calendar_schedule_id_seq OWNED BY public.calendar_schedule.id;


--
-- Name: checkin_comments; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.checkin_comments (
    checkin_id bigint NOT NULL,
    comment_id bigint NOT NULL,
    created_at timestamp(6) without time zone,
    updated_at timestamp(6) without time zone,
    user_id bigint NOT NULL,
    content text NOT NULL
);


--
-- Name: checkin_comments_comment_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.checkin_comments_comment_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: checkin_comments_comment_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.checkin_comments_comment_id_seq OWNED BY public.checkin_comments.comment_id;


--
-- Name: checkin_reactions; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.checkin_reactions (
    checkin_id bigint NOT NULL,
    created_at timestamp(6) without time zone,
    reaction_id bigint NOT NULL,
    updated_at timestamp(6) without time zone,
    user_id bigint NOT NULL,
    emoji character varying(10) NOT NULL
);


--
-- Name: checkin_reactions_reaction_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.checkin_reactions_reaction_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: checkin_reactions_reaction_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.checkin_reactions_reaction_id_seq OWNED BY public.checkin_reactions.reaction_id;


--
-- Name: checkins; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.checkins (
    checkin_date date NOT NULL,
    is_late boolean,
    value_reported numeric(10,2),
    action_id bigint NOT NULL,
    checkin_id bigint NOT NULL,
    created_at timestamp(6) without time zone,
    distance_earned bigint,
    task_id bigint,
    updated_at timestamp(6) without time zone,
    user_id bigint NOT NULL,
    status character varying(20) NOT NULL,
    ai_feedback text,
    note text,
    proof_image_url text,
    difficulty character varying(20),
    CONSTRAINT checkins_difficulty_check CHECK (((difficulty)::text = ANY (ARRAY[('TOO_HARD'::character varying)::text, ('JUST_RIGHT'::character varying)::text, ('TOO_EASY'::character varying)::text]))),
    CONSTRAINT checkins_status_check CHECK (((status)::text = ANY (ARRAY[('SUBMITTED'::character varying)::text, ('VERIFIED'::character varying)::text, ('REJECTED'::character varying)::text, ('LATE'::character varying)::text])))
);


--
-- Name: checkins_checkin_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.checkins_checkin_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: checkins_checkin_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.checkins_checkin_id_seq OWNED BY public.checkins.checkin_id;


--
-- Name: crew_invites; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.crew_invites (
    created_at timestamp(6) without time zone NOT NULL,
    expires_at timestamp(6) without time zone NOT NULL,
    invite_id bigint NOT NULL,
    inviter_id bigint NOT NULL,
    workspace_id bigint NOT NULL,
    invite_code character varying(20) NOT NULL,
    status character varying(255) NOT NULL,
    CONSTRAINT crew_invites_status_check CHECK (((status)::text = ANY (ARRAY[('PENDING'::character varying)::text, ('ACCEPTED'::character varying)::text, ('EXPIRED'::character varying)::text])))
);


--
-- Name: crew_invites_invite_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.crew_invites_invite_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: crew_invites_invite_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.crew_invites_invite_id_seq OWNED BY public.crew_invites.invite_id;


--
-- Name: crew_notices; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.crew_notices (
    is_pinned boolean NOT NULL,
    author_id bigint NOT NULL,
    created_at timestamp(6) without time zone,
    notice_id bigint NOT NULL,
    updated_at timestamp(6) without time zone,
    workspace_id bigint NOT NULL,
    title character varying(200) NOT NULL,
    content text NOT NULL
);


--
-- Name: crew_notices_notice_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.crew_notices_notice_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: crew_notices_notice_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.crew_notices_notice_id_seq OWNED BY public.crew_notices.notice_id;


--
-- Name: daily_briefings; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.daily_briefings (
    briefing_id bigint NOT NULL,
    user_id bigint NOT NULL,
    briefing_date date NOT NULL,
    content jsonb NOT NULL,
    advice text,
    ai_generated boolean DEFAULT false NOT NULL,
    plan_key character varying(200) NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL
);


--
-- Name: daily_briefings_briefing_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.daily_briefings_briefing_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: daily_briefings_briefing_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.daily_briefings_briefing_id_seq OWNED BY public.daily_briefings.briefing_id;


--
-- Name: daily_checkin_tasks; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.daily_checkin_tasks (
    task_date date NOT NULL,
    action_id bigint NOT NULL,
    completed_at timestamp(6) without time zone,
    created_at timestamp(6) without time zone,
    due_at timestamp(6) without time zone,
    goal_id bigint NOT NULL,
    task_id bigint NOT NULL,
    updated_at timestamp(6) without time zone,
    user_id bigint NOT NULL,
    action_kind character varying(20) NOT NULL,
    status character varying(20) NOT NULL,
    verification_method character varying(30) NOT NULL,
    title character varying(120) NOT NULL,
    description text,
    CONSTRAINT daily_checkin_tasks_action_kind_check CHECK (((action_kind)::text = ANY (ARRAY[('EXECUTION'::character varying)::text, ('MEASUREMENT'::character varying)::text]))),
    CONSTRAINT daily_checkin_tasks_status_check CHECK (((status)::text = ANY (ARRAY[('PENDING'::character varying)::text, ('COMPLETED'::character varying)::text, ('SKIPPED'::character varying)::text, ('MISSED'::character varying)::text])))
);


--
-- Name: daily_checkin_tasks_task_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.daily_checkin_tasks_task_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: daily_checkin_tasks_task_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.daily_checkin_tasks_task_id_seq OWNED BY public.daily_checkin_tasks.task_id;


--
-- Name: daily_conditions; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.daily_conditions (
    condition_id bigint NOT NULL,
    user_id bigint NOT NULL,
    condition_date date NOT NULL,
    score integer NOT NULL,
    note character varying(100),
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    CONSTRAINT daily_conditions_score_check CHECK (((score >= 1) AND (score <= 5)))
);


--
-- Name: daily_conditions_condition_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.daily_conditions_condition_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: daily_conditions_condition_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.daily_conditions_condition_id_seq OWNED BY public.daily_conditions.condition_id;


--
-- Name: daily_inspirations; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.daily_inspirations (
    target_date date NOT NULL,
    created_at timestamp(6) without time zone,
    id bigint NOT NULL,
    updated_at timestamp(6) without time zone,
    user_id bigint NOT NULL,
    author character varying(200),
    quote character varying(1000) NOT NULL,
    ai_advice character varying(2000)
);


--
-- Name: daily_inspirations_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.daily_inspirations_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: daily_inspirations_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.daily_inspirations_id_seq OWNED BY public.daily_inspirations.id;


--
-- Name: delayed_race_tasks; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.delayed_race_tasks (
    max_retries integer,
    retry_count integer,
    created_at timestamp(6) without time zone,
    executed_at timestamp(6) without time zone,
    scheduled_at timestamp(6) without time zone NOT NULL,
    task_id bigint NOT NULL,
    user_id bigint NOT NULL,
    last_error text,
    status character varying(255) NOT NULL,
    task_type character varying(255) NOT NULL,
    task_data jsonb,
    CONSTRAINT delayed_race_tasks_status_check CHECK (((status)::text = ANY (ARRAY[('SCHEDULED'::character varying)::text, ('EXECUTED'::character varying)::text, ('CANCELLED'::character varying)::text, ('FAILED'::character varying)::text]))),
    CONSTRAINT delayed_race_tasks_task_type_check CHECK (((task_type)::text = ANY (ARRAY[('RECOVERY_MODE'::character varying)::text, ('APPROVAL_REMINDER'::character varying)::text])))
);


--
-- Name: delayed_race_tasks_task_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.delayed_race_tasks_task_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: delayed_race_tasks_task_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.delayed_race_tasks_task_id_seq OWNED BY public.delayed_race_tasks.task_id;


--
-- Name: feed_comments; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.feed_comments (
    likes_count integer NOT NULL,
    comment_id bigint NOT NULL,
    created_at timestamp(6) without time zone,
    feed_id bigint NOT NULL,
    parent_comment_id bigint,
    updated_at timestamp(6) without time zone,
    user_id bigint NOT NULL,
    content text NOT NULL
);


--
-- Name: feed_comments_comment_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.feed_comments_comment_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: feed_comments_comment_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.feed_comments_comment_id_seq OWNED BY public.feed_comments.comment_id;


--
-- Name: feed_reactions; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.feed_reactions (
    created_at timestamp(6) without time zone NOT NULL,
    feed_id bigint NOT NULL,
    reaction_id bigint NOT NULL,
    user_id bigint NOT NULL,
    sticker_code character varying(50),
    reaction_type character varying(255) NOT NULL,
    CONSTRAINT feed_reactions_reaction_type_check CHECK (((reaction_type)::text = ANY (ARRAY[('LIKE'::character varying)::text, ('CHEER'::character varying)::text, ('FIRE'::character varying)::text, ('BOOST'::character varying)::text])))
);


--
-- Name: feed_reactions_reaction_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.feed_reactions_reaction_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: feed_reactions_reaction_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.feed_reactions_reaction_id_seq OWNED BY public.feed_reactions.reaction_id;


--
-- Name: feeds; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.feeds (
    comments_count integer NOT NULL,
    is_pinned boolean NOT NULL,
    likes_count integer NOT NULL,
    checkin_id bigint,
    created_at timestamp(6) without time zone,
    feed_id bigint NOT NULL,
    goal_id bigint,
    updated_at timestamp(6) without time zone,
    user_id bigint NOT NULL,
    workspace_id bigint,
    race_message character varying(200),
    content text,
    feed_type character varying(255) NOT NULL,
    CONSTRAINT feeds_feed_type_check CHECK (((feed_type)::text = ANY (ARRAY[('CHECKIN'::character varying)::text, ('MILESTONE'::character varying)::text, ('UPGRADE'::character varying)::text, ('ACHIEVEMENT'::character varying)::text])))
);


--
-- Name: feeds_feed_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.feeds_feed_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: feeds_feed_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.feeds_feed_id_seq OWNED BY public.feeds.feed_id;


--
-- Name: goals; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.goals (
    action_completion_rate numeric(5,2),
    check_in_rate numeric(5,2),
    completion_rate numeric(5,2),
    is_ai_generated boolean,
    is_evaluated boolean DEFAULT false NOT NULL,
    outcome_progress_rate numeric(5,2),
    start_date date NOT NULL,
    target_date date NOT NULL,
    completed_at timestamp(6) without time zone,
    created_at timestamp(6) without time zone,
    goal_id bigint NOT NULL,
    original_goal_id bigint,
    updated_at timestamp(6) without time zone,
    user_id bigint NOT NULL,
    workspace_id bigint,
    medal_type character varying(20),
    category character varying(50),
    race_course character varying(100),
    title character varying(200) NOT NULL,
    description text,
    goal_type character varying(255) NOT NULL,
    status character varying(255),
    type_specific_data jsonb,
    CONSTRAINT goals_goal_type_check CHECK (((goal_type)::text = ANY (ARRAY[('TYPE_A'::character varying)::text, ('TYPE_B'::character varying)::text, ('TYPE_C'::character varying)::text, ('TYPE_D'::character varying)::text]))),
    CONSTRAINT goals_medal_type_check CHECK (((medal_type)::text = ANY (ARRAY[('PLATINUM'::character varying)::text, ('GOLD'::character varying)::text, ('SILVER'::character varying)::text, ('BRONZE'::character varying)::text, ('NONE'::character varying)::text])))
);


--
-- Name: goals_goal_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.goals_goal_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: goals_goal_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.goals_goal_id_seq OWNED BY public.goals.goal_id;


--
-- Name: notifications; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.notifications (
    created_at timestamp(6) without time zone,
    notification_id bigint NOT NULL,
    read_at timestamp(6) without time zone,
    updated_at timestamp(6) without time zone,
    user_id bigint NOT NULL,
    type character varying(30) NOT NULL,
    title character varying(100) NOT NULL,
    deep_link character varying(200),
    body character varying(500) NOT NULL,
    CONSTRAINT notifications_type_check CHECK (((type)::text = ANY (ARRAY[('AI_INTERVENTION'::character varying)::text, ('AI_REPORT'::character varying)::text, ('CHECKIN_CREATED'::character varying)::text, ('CHECKIN_STATUS'::character varying)::text, ('CHECKIN_REMINDER'::character varying)::text, ('CREW_ACTIVITY'::character varying)::text, ('COMMENT'::character varying)::text, ('REACTION'::character varying)::text, ('GOAL_CREATED'::character varying)::text, ('CREW_CREATED'::character varying)::text, ('COURSE_DESIGNED'::character varying)::text, ('SYSTEM'::character varying)::text, ('CALENDAR_RECONNECT'::character varying)::text])))
);


--
-- Name: notifications_notification_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.notifications_notification_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: notifications_notification_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.notifications_notification_id_seq OWNED BY public.notifications.notification_id;


--
-- Name: personal_reports; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.personal_reports (
    report_id bigint NOT NULL,
    user_id bigint NOT NULL,
    goal_id bigint,
    report_type character varying(20) NOT NULL,
    period_start date NOT NULL,
    period_end date NOT NULL,
    title character varying(120) NOT NULL,
    persona_name character varying(60),
    headline text,
    completion_rate integer DEFAULT 0 NOT NULL,
    content jsonb NOT NULL,
    is_read boolean DEFAULT false NOT NULL,
    is_pinned boolean DEFAULT false NOT NULL,
    created_at timestamp without time zone,
    updated_at timestamp without time zone
);


--
-- Name: personal_reports_report_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.personal_reports_report_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: personal_reports_report_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.personal_reports_report_id_seq OWNED BY public.personal_reports.report_id;


--
-- Name: profile; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.profile (
    completed_checkins_count integer NOT NULL,
    current_streak integer NOT NULL,
    current_xp integer NOT NULL,
    longest_streak integer NOT NULL,
    max_xp integer NOT NULL,
    total_distance double precision NOT NULL,
    vehicle_level integer NOT NULL,
    id bigint NOT NULL,
    member_id bigint,
    user_handle character varying(255),
    vehicle_name character varying(255)
);


--
-- Name: profile_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.profile_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: profile_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.profile_id_seq OWNED BY public.profile.id;


--
-- Name: race_result_reports; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.race_result_reports (
    active_days integer,
    ai_redesign_count integer,
    final_completion_rate double precision,
    longest_streak integer,
    successful_checkins integer,
    total_checkins integer,
    total_days integer,
    created_at timestamp(6) without time zone,
    goal_id bigint NOT NULL,
    report_id bigint NOT NULL,
    updated_at timestamp(6) without time zone,
    user_id bigint NOT NULL,
    result_status character varying(20),
    encouragement_message text,
    next_action_recommendation text,
    top_failure_reasons jsonb
);


--
-- Name: race_result_reports_report_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.race_result_reports_report_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: race_result_reports_report_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.race_result_reports_report_id_seq OWNED BY public.race_result_reports.report_id;


--
-- Name: rankings; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.rankings (
    period_end date NOT NULL,
    period_start date NOT NULL,
    calculated_at timestamp(6) without time zone NOT NULL,
    ranking_id bigint NOT NULL,
    workspace_id bigint NOT NULL,
    ranking_type character varying(255) NOT NULL,
    ranking_data jsonb,
    CONSTRAINT rankings_ranking_type_check CHECK (((ranking_type)::text = ANY (ARRAY[('DAILY'::character varying)::text, ('WEEKLY'::character varying)::text, ('MONTHLY'::character varying)::text, ('ALL_TIME'::character varying)::text])))
);


--
-- Name: rankings_ranking_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.rankings_ranking_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: rankings_ranking_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.rankings_ranking_id_seq OWNED BY public.rankings.ranking_id;


--
-- Name: user_activity_logs; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.user_activity_logs (
    created_at timestamp(6) without time zone,
    log_id bigint NOT NULL,
    updated_at timestamp(6) without time zone,
    user_id bigint NOT NULL,
    activity_type character varying(30) NOT NULL,
    activity_data jsonb,
    CONSTRAINT user_activity_logs_activity_type_check CHECK (((activity_type)::text = ANY (ARRAY[('SIGN_UP'::character varying)::text, ('SURVEY_SUBMIT'::character varying)::text, ('CREW_JOIN'::character varying)::text, ('CREW_LEAVE'::character varying)::text, ('ACTION_SUCCESS'::character varying)::text, ('ACTION_FAIL'::character varying)::text, ('GOAL_COMPLETED'::character varying)::text, ('NEW_AI_DESIGN'::character varying)::text, ('APP_OPEN'::character varying)::text])))
);


--
-- Name: user_activity_logs_log_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.user_activity_logs_log_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: user_activity_logs_log_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.user_activity_logs_log_id_seq OWNED BY public.user_activity_logs.log_id;


--
-- Name: user_contexts; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.user_contexts (
    version integer,
    context_id bigint NOT NULL,
    created_at timestamp(6) without time zone,
    updated_at timestamp(6) without time zone,
    user_id bigint NOT NULL,
    available_time character varying(20),
    experience_level character varying(20),
    hard_time character varying(20),
    lifestyle character varying(20),
    past_attempt character varying(20),
    motivation character varying(50),
    extra_note text,
    ai_context_data jsonb
);


--
-- Name: user_contexts_context_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.user_contexts_context_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: user_contexts_context_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.user_contexts_context_id_seq OWNED BY public.user_contexts.context_id;


--
-- Name: user_memory; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.user_memory (
    memory_id bigint NOT NULL,
    user_id bigint NOT NULL,
    goal_id bigint,
    kind character varying(40) NOT NULL,
    fact_key character varying(60),
    statement character varying(300) NOT NULL,
    confidence double precision NOT NULL,
    source character varying(30) NOT NULL,
    evidence jsonb,
    last_seen date NOT NULL,
    status character varying(20) NOT NULL,
    pinned boolean DEFAULT false NOT NULL,
    superseded_by bigint,
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    valid_until date,
    user_verdict character varying(20),
    verdict_at timestamp without time zone
);


--
-- Name: user_memory_memory_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.user_memory_memory_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: user_memory_memory_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.user_memory_memory_id_seq OWNED BY public.user_memory.memory_id;


--
-- Name: user_situations; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.user_situations (
    situation_id bigint NOT NULL,
    user_id bigint NOT NULL,
    type character varying(20) NOT NULL,
    start_date date NOT NULL,
    end_date date NOT NULL,
    note character varying(100),
    created_at timestamp without time zone DEFAULT now() NOT NULL,
    updated_at timestamp without time zone DEFAULT now() NOT NULL,
    CONSTRAINT ck_user_situations_period CHECK ((end_date >= start_date))
);


--
-- Name: user_situations_situation_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.user_situations_situation_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: user_situations_situation_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.user_situations_situation_id_seq OWNED BY public.user_situations.situation_id;


--
-- Name: users; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.users (
    ai_analysis_score numeric(3,2) NOT NULL,
    consecutive_failures integer NOT NULL,
    current_streak integer NOT NULL,
    energy integer NOT NULL,
    exp integer NOT NULL,
    longest_streak integer NOT NULL,
    morning_briefing_time time(6) without time zone NOT NULL,
    pt integer DEFAULT 0 NOT NULL,
    recovery_mode boolean NOT NULL,
    streak_protection_count integer DEFAULT 0 NOT NULL,
    vehicle_level integer NOT NULL,
    created_at timestamp(6) without time zone,
    last_ai_intervention_at timestamp(6) without time zone,
    total bigint NOT NULL,
    updated_at timestamp(6) without time zone,
    user_id bigint NOT NULL,
    phone character varying(20),
    username character varying(50) NOT NULL,
    vehicle_name character varying(50) NOT NULL,
    email character varying(100) NOT NULL,
    push_token character varying(200),
    profile_image_url character varying(500),
    nickname character varying(255) NOT NULL,
    password_hash character varying(255) NOT NULL,
    role character varying(255) NOT NULL,
    status character varying(255) DEFAULT 'ACTIVE'::character varying NOT NULL,
    coach_style character varying(20),
    ai_training_consent boolean DEFAULT false NOT NULL,
    ai_training_consented_at timestamp without time zone,
    chat_learning boolean DEFAULT true NOT NULL,
    vehicle_color character varying(16),
    notify_checkin boolean DEFAULT true NOT NULL,
    notify_report boolean DEFAULT true NOT NULL
);


--
-- Name: users_user_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.users_user_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: users_user_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.users_user_id_seq OWNED BY public.users.user_id;


--
-- Name: workspace_members; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.workspace_members (
    member_completion_rate numeric(5,2),
    member_rank integer,
    joined_at timestamp(6) without time zone NOT NULL,
    member_id bigint NOT NULL,
    member_total_distance bigint NOT NULL,
    user_id bigint NOT NULL,
    workspace_id bigint NOT NULL,
    role character varying(255) NOT NULL,
    CONSTRAINT workspace_members_role_check CHECK (((role)::text = ANY (ARRAY[('LEADER'::character varying)::text, ('RACER'::character varying)::text])))
);


--
-- Name: workspace_members_member_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.workspace_members_member_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: workspace_members_member_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.workspace_members_member_id_seq OWNED BY public.workspace_members.member_id;


--
-- Name: workspaces; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.workspaces (
    average_completion_rate numeric(5,2),
    current_members_count integer NOT NULL,
    end_date date,
    is_public boolean NOT NULL,
    max_members integer NOT NULL,
    recruit_end_date date,
    recruit_start_date date,
    start_date date,
    created_at timestamp(6) without time zone,
    creator_id bigint NOT NULL,
    total_team_distance bigint NOT NULL,
    updated_at timestamp(6) without time zone,
    workspace_id bigint NOT NULL,
    track_theme character varying(50),
    name character varying(100) NOT NULL,
    crew_goal character varying(300),
    cover_image_url character varying(500),
    description text,
    status character varying(255) DEFAULT 'RECRUITING'::character varying NOT NULL,
    workspace_type character varying(255) NOT NULL,
    CONSTRAINT workspaces_status_check CHECK (((status)::text = ANY (ARRAY[('RECRUITING'::character varying)::text, ('WAITING_TO_START'::character varying)::text, ('IN_PROGRESS'::character varying)::text, ('COMPLETED'::character varying)::text, ('CANCELED'::character varying)::text]))),
    CONSTRAINT workspaces_workspace_type_check CHECK (((workspace_type)::text = ANY (ARRAY[('SOLO'::character varying)::text, ('SQUAD'::character varying)::text])))
);


--
-- Name: workspaces_workspace_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.workspaces_workspace_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: workspaces_workspace_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.workspaces_workspace_id_seq OWNED BY public.workspaces.workspace_id;


--
-- Name: actions action_id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.actions ALTER COLUMN action_id SET DEFAULT nextval('public.actions_action_id_seq'::regclass);


--
-- Name: admin_console_records record_id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.admin_console_records ALTER COLUMN record_id SET DEFAULT nextval('public.admin_console_records_record_id_seq'::regclass);


--
-- Name: ai_design_histories history_id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ai_design_histories ALTER COLUMN history_id SET DEFAULT nextval('public.ai_design_histories_history_id_seq'::regclass);


--
-- Name: ai_event_log event_id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ai_event_log ALTER COLUMN event_id SET DEFAULT nextval('public.ai_event_log_event_id_seq'::regclass);


--
-- Name: ai_feedback feedback_id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ai_feedback ALTER COLUMN feedback_id SET DEFAULT nextval('public.ai_feedback_feedback_id_seq'::regclass);


--
-- Name: ai_interventions intervention_id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ai_interventions ALTER COLUMN intervention_id SET DEFAULT nextval('public.ai_interventions_intervention_id_seq'::regclass);


--
-- Name: ai_recommendations recommendation_id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ai_recommendations ALTER COLUMN recommendation_id SET DEFAULT nextval('public.ai_recommendations_recommendation_id_seq'::regclass);


--
-- Name: aichat_message id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.aichat_message ALTER COLUMN id SET DEFAULT nextval('public.aichat_message_id_seq'::regclass);


--
-- Name: aichat_session id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.aichat_session ALTER COLUMN id SET DEFAULT nextval('public.aichat_session_id_seq'::regclass);


--
-- Name: calendar_connection calendar_connection_id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.calendar_connection ALTER COLUMN calendar_connection_id SET DEFAULT nextval('public.calendar_connection_calendar_connection_id_seq'::regclass);


--
-- Name: calendar_schedule id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.calendar_schedule ALTER COLUMN id SET DEFAULT nextval('public.calendar_schedule_id_seq'::regclass);


--
-- Name: checkin_comments comment_id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.checkin_comments ALTER COLUMN comment_id SET DEFAULT nextval('public.checkin_comments_comment_id_seq'::regclass);


--
-- Name: checkin_reactions reaction_id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.checkin_reactions ALTER COLUMN reaction_id SET DEFAULT nextval('public.checkin_reactions_reaction_id_seq'::regclass);


--
-- Name: checkins checkin_id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.checkins ALTER COLUMN checkin_id SET DEFAULT nextval('public.checkins_checkin_id_seq'::regclass);


--
-- Name: crew_invites invite_id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.crew_invites ALTER COLUMN invite_id SET DEFAULT nextval('public.crew_invites_invite_id_seq'::regclass);


--
-- Name: crew_notices notice_id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.crew_notices ALTER COLUMN notice_id SET DEFAULT nextval('public.crew_notices_notice_id_seq'::regclass);


--
-- Name: daily_briefings briefing_id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.daily_briefings ALTER COLUMN briefing_id SET DEFAULT nextval('public.daily_briefings_briefing_id_seq'::regclass);


--
-- Name: daily_checkin_tasks task_id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.daily_checkin_tasks ALTER COLUMN task_id SET DEFAULT nextval('public.daily_checkin_tasks_task_id_seq'::regclass);


--
-- Name: daily_conditions condition_id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.daily_conditions ALTER COLUMN condition_id SET DEFAULT nextval('public.daily_conditions_condition_id_seq'::regclass);


--
-- Name: daily_inspirations id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.daily_inspirations ALTER COLUMN id SET DEFAULT nextval('public.daily_inspirations_id_seq'::regclass);


--
-- Name: delayed_race_tasks task_id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.delayed_race_tasks ALTER COLUMN task_id SET DEFAULT nextval('public.delayed_race_tasks_task_id_seq'::regclass);


--
-- Name: feed_comments comment_id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.feed_comments ALTER COLUMN comment_id SET DEFAULT nextval('public.feed_comments_comment_id_seq'::regclass);


--
-- Name: feed_reactions reaction_id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.feed_reactions ALTER COLUMN reaction_id SET DEFAULT nextval('public.feed_reactions_reaction_id_seq'::regclass);


--
-- Name: feeds feed_id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.feeds ALTER COLUMN feed_id SET DEFAULT nextval('public.feeds_feed_id_seq'::regclass);


--
-- Name: goals goal_id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.goals ALTER COLUMN goal_id SET DEFAULT nextval('public.goals_goal_id_seq'::regclass);


--
-- Name: notifications notification_id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.notifications ALTER COLUMN notification_id SET DEFAULT nextval('public.notifications_notification_id_seq'::regclass);


--
-- Name: personal_reports report_id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.personal_reports ALTER COLUMN report_id SET DEFAULT nextval('public.personal_reports_report_id_seq'::regclass);


--
-- Name: profile id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.profile ALTER COLUMN id SET DEFAULT nextval('public.profile_id_seq'::regclass);


--
-- Name: race_result_reports report_id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.race_result_reports ALTER COLUMN report_id SET DEFAULT nextval('public.race_result_reports_report_id_seq'::regclass);


--
-- Name: rankings ranking_id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.rankings ALTER COLUMN ranking_id SET DEFAULT nextval('public.rankings_ranking_id_seq'::regclass);


--
-- Name: user_activity_logs log_id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.user_activity_logs ALTER COLUMN log_id SET DEFAULT nextval('public.user_activity_logs_log_id_seq'::regclass);


--
-- Name: user_contexts context_id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.user_contexts ALTER COLUMN context_id SET DEFAULT nextval('public.user_contexts_context_id_seq'::regclass);


--
-- Name: user_memory memory_id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.user_memory ALTER COLUMN memory_id SET DEFAULT nextval('public.user_memory_memory_id_seq'::regclass);


--
-- Name: user_situations situation_id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.user_situations ALTER COLUMN situation_id SET DEFAULT nextval('public.user_situations_situation_id_seq'::regclass);


--
-- Name: users user_id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users ALTER COLUMN user_id SET DEFAULT nextval('public.users_user_id_seq'::regclass);


--
-- Name: workspace_members member_id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.workspace_members ALTER COLUMN member_id SET DEFAULT nextval('public.workspace_members_member_id_seq'::regclass);


--
-- Name: workspaces workspace_id; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.workspaces ALTER COLUMN workspace_id SET DEFAULT nextval('public.workspaces_workspace_id_seq'::regclass);


--
-- Name: actions actions_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.actions
    ADD CONSTRAINT actions_pkey PRIMARY KEY (action_id);


--
-- Name: admin_console_records admin_console_records_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.admin_console_records
    ADD CONSTRAINT admin_console_records_pkey PRIMARY KEY (record_id);


--
-- Name: ai_design_histories ai_design_histories_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ai_design_histories
    ADD CONSTRAINT ai_design_histories_pkey PRIMARY KEY (history_id);


--
-- Name: ai_event_log ai_event_log_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ai_event_log
    ADD CONSTRAINT ai_event_log_pkey PRIMARY KEY (event_id);


--
-- Name: ai_feedback ai_feedback_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ai_feedback
    ADD CONSTRAINT ai_feedback_pkey PRIMARY KEY (feedback_id);


--
-- Name: ai_interventions ai_interventions_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ai_interventions
    ADD CONSTRAINT ai_interventions_pkey PRIMARY KEY (intervention_id);


--
-- Name: ai_recommendations ai_recommendations_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ai_recommendations
    ADD CONSTRAINT ai_recommendations_pkey PRIMARY KEY (recommendation_id);


--
-- Name: aichat_message aichat_message_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.aichat_message
    ADD CONSTRAINT aichat_message_pkey PRIMARY KEY (id);


--
-- Name: aichat_session aichat_session_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.aichat_session
    ADD CONSTRAINT aichat_session_pkey PRIMARY KEY (id);


--
-- Name: calendar_connection calendar_connection_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.calendar_connection
    ADD CONSTRAINT calendar_connection_pkey PRIMARY KEY (calendar_connection_id);


--
-- Name: calendar_connection calendar_connection_user_id_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.calendar_connection
    ADD CONSTRAINT calendar_connection_user_id_key UNIQUE (user_id);


--
-- Name: calendar_oauth_request calendar_oauth_request_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.calendar_oauth_request
    ADD CONSTRAINT calendar_oauth_request_pkey PRIMARY KEY (nonce);


--
-- Name: calendar_schedule calendar_schedule_event_id_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.calendar_schedule
    ADD CONSTRAINT calendar_schedule_event_id_key UNIQUE (event_id);


--
-- Name: calendar_schedule calendar_schedule_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.calendar_schedule
    ADD CONSTRAINT calendar_schedule_pkey PRIMARY KEY (id);


--
-- Name: checkin_comments checkin_comments_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.checkin_comments
    ADD CONSTRAINT checkin_comments_pkey PRIMARY KEY (comment_id);


--
-- Name: checkin_reactions checkin_reactions_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.checkin_reactions
    ADD CONSTRAINT checkin_reactions_pkey PRIMARY KEY (reaction_id);


--
-- Name: checkins checkins_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.checkins
    ADD CONSTRAINT checkins_pkey PRIMARY KEY (checkin_id);


--
-- Name: crew_invites crew_invites_invite_code_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.crew_invites
    ADD CONSTRAINT crew_invites_invite_code_key UNIQUE (invite_code);


--
-- Name: crew_invites crew_invites_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.crew_invites
    ADD CONSTRAINT crew_invites_pkey PRIMARY KEY (invite_id);


--
-- Name: crew_notices crew_notices_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.crew_notices
    ADD CONSTRAINT crew_notices_pkey PRIMARY KEY (notice_id);


--
-- Name: daily_briefings daily_briefings_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.daily_briefings
    ADD CONSTRAINT daily_briefings_pkey PRIMARY KEY (briefing_id);


--
-- Name: daily_checkin_tasks daily_checkin_tasks_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.daily_checkin_tasks
    ADD CONSTRAINT daily_checkin_tasks_pkey PRIMARY KEY (task_id);


--
-- Name: daily_conditions daily_conditions_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.daily_conditions
    ADD CONSTRAINT daily_conditions_pkey PRIMARY KEY (condition_id);


--
-- Name: daily_inspirations daily_inspirations_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.daily_inspirations
    ADD CONSTRAINT daily_inspirations_pkey PRIMARY KEY (id);


--
-- Name: delayed_race_tasks delayed_race_tasks_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.delayed_race_tasks
    ADD CONSTRAINT delayed_race_tasks_pkey PRIMARY KEY (task_id);


--
-- Name: feed_comments feed_comments_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.feed_comments
    ADD CONSTRAINT feed_comments_pkey PRIMARY KEY (comment_id);


--
-- Name: feed_reactions feed_reactions_feed_id_user_id_reaction_type_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.feed_reactions
    ADD CONSTRAINT feed_reactions_feed_id_user_id_reaction_type_key UNIQUE (feed_id, user_id, reaction_type);


--
-- Name: feed_reactions feed_reactions_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.feed_reactions
    ADD CONSTRAINT feed_reactions_pkey PRIMARY KEY (reaction_id);


--
-- Name: feeds feeds_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.feeds
    ADD CONSTRAINT feeds_pkey PRIMARY KEY (feed_id);


--
-- Name: goals goals_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.goals
    ADD CONSTRAINT goals_pkey PRIMARY KEY (goal_id);


--
-- Name: notifications notifications_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.notifications
    ADD CONSTRAINT notifications_pkey PRIMARY KEY (notification_id);


--
-- Name: personal_reports personal_reports_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.personal_reports
    ADD CONSTRAINT personal_reports_pkey PRIMARY KEY (report_id);


--
-- Name: profile profile_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.profile
    ADD CONSTRAINT profile_pkey PRIMARY KEY (id);


--
-- Name: race_result_reports race_result_reports_goal_id_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.race_result_reports
    ADD CONSTRAINT race_result_reports_goal_id_key UNIQUE (goal_id);


--
-- Name: race_result_reports race_result_reports_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.race_result_reports
    ADD CONSTRAINT race_result_reports_pkey PRIMARY KEY (report_id);


--
-- Name: rankings rankings_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.rankings
    ADD CONSTRAINT rankings_pkey PRIMARY KEY (ranking_id);


--
-- Name: workspace_members uk6se2rw5firt04m4vpmqvbnr4u; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.workspace_members
    ADD CONSTRAINT uk6se2rw5firt04m4vpmqvbnr4u UNIQUE (workspace_id, user_id);


--
-- Name: daily_briefings uk_daily_briefings_user_date; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.daily_briefings
    ADD CONSTRAINT uk_daily_briefings_user_date UNIQUE (user_id, briefing_date);


--
-- Name: daily_conditions uk_daily_conditions_user_date; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.daily_conditions
    ADD CONSTRAINT uk_daily_conditions_user_date UNIQUE (user_id, condition_date);


--
-- Name: daily_inspirations uk_inspiration_user_date; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.daily_inspirations
    ADD CONSTRAINT uk_inspiration_user_date UNIQUE (user_id, target_date);


--
-- Name: feed_reactions ukbrwqk8kc60lqu67nrgappargd; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.feed_reactions
    ADD CONSTRAINT ukbrwqk8kc60lqu67nrgappargd UNIQUE (feed_id, user_id, reaction_type);


--
-- Name: checkin_reactions uq_checkin_reaction_user_emoji; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.checkin_reactions
    ADD CONSTRAINT uq_checkin_reaction_user_emoji UNIQUE (checkin_id, user_id, emoji);


--
-- Name: user_activity_logs user_activity_logs_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.user_activity_logs
    ADD CONSTRAINT user_activity_logs_pkey PRIMARY KEY (log_id);


--
-- Name: user_contexts user_contexts_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.user_contexts
    ADD CONSTRAINT user_contexts_pkey PRIMARY KEY (context_id);


--
-- Name: user_contexts user_contexts_user_id_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.user_contexts
    ADD CONSTRAINT user_contexts_user_id_key UNIQUE (user_id);


--
-- Name: user_memory user_memory_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.user_memory
    ADD CONSTRAINT user_memory_pkey PRIMARY KEY (memory_id);


--
-- Name: user_situations user_situations_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.user_situations
    ADD CONSTRAINT user_situations_pkey PRIMARY KEY (situation_id);


--
-- Name: users users_email_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_email_key UNIQUE (email);


--
-- Name: users users_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_pkey PRIMARY KEY (user_id);


--
-- Name: users users_username_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_username_key UNIQUE (username);


--
-- Name: workspace_members workspace_members_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.workspace_members
    ADD CONSTRAINT workspace_members_pkey PRIMARY KEY (member_id);


--
-- Name: workspace_members workspace_members_workspace_id_user_id_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.workspace_members
    ADD CONSTRAINT workspace_members_workspace_id_user_id_key UNIQUE (workspace_id, user_id);


--
-- Name: workspaces workspaces_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.workspaces
    ADD CONSTRAINT workspaces_pkey PRIMARY KEY (workspace_id);


--
-- Name: idx_activity_type; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_activity_type ON public.user_activity_logs USING btree (activity_type);


--
-- Name: idx_activity_user; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_activity_user ON public.user_activity_logs USING btree (user_id);


--
-- Name: idx_admin_record_type_created; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_admin_record_type_created ON public.admin_console_records USING btree (record_type, created_at DESC);


--
-- Name: idx_admin_record_type_status; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_admin_record_type_status ON public.admin_console_records USING btree (record_type, status);


--
-- Name: idx_ai_event_log_pending_outcome; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_ai_event_log_pending_outcome ON public.ai_event_log USING btree (created_at) WHERE (outcome IS NULL);


--
-- Name: idx_ai_event_log_user_created; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_ai_event_log_user_created ON public.ai_event_log USING btree (user_id, created_at);


--
-- Name: idx_ai_feedback_user_created; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_ai_feedback_user_created ON public.ai_feedback USING btree (user_id, created_at);


--
-- Name: idx_calendar_connection_status; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_calendar_connection_status ON public.calendar_connection USING btree (status);


--
-- Name: idx_calendar_schedule_queue; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_calendar_schedule_queue ON public.calendar_schedule USING btree (status, next_attempt_at);


--
-- Name: idx_checkin_action_date; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_checkin_action_date ON public.checkins USING btree (action_id, checkin_date);


--
-- Name: idx_checkin_comment_checkin; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_checkin_comment_checkin ON public.checkin_comments USING btree (checkin_id);


--
-- Name: idx_checkin_comment_user; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_checkin_comment_user ON public.checkin_comments USING btree (user_id);


--
-- Name: idx_checkin_reaction_checkin; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_checkin_reaction_checkin ON public.checkin_reactions USING btree (checkin_id);


--
-- Name: idx_checkin_task_date; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_checkin_task_date ON public.checkins USING btree (task_id, checkin_date);


--
-- Name: idx_checkin_user_date; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_checkin_user_date ON public.checkins USING btree (user_id, checkin_date);


--
-- Name: idx_comment_feed; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_comment_feed ON public.feed_comments USING btree (feed_id);


--
-- Name: idx_comment_parent; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_comment_parent ON public.feed_comments USING btree (parent_comment_id);


--
-- Name: idx_creator; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_creator ON public.workspaces USING btree (creator_id);


--
-- Name: idx_crew_notice_crew; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_crew_notice_crew ON public.crew_notices USING btree (workspace_id);


--
-- Name: idx_design_goal; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_design_goal ON public.ai_design_histories USING btree (goal_id);


--
-- Name: idx_design_user; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_design_user ON public.ai_design_histories USING btree (user_id);


--
-- Name: idx_feed_type; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_feed_type ON public.feeds USING btree (feed_type);


--
-- Name: idx_feed_user; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_feed_user ON public.feeds USING btree (user_id);


--
-- Name: idx_feed_workspace; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_feed_workspace ON public.feeds USING btree (workspace_id);


--
-- Name: idx_goal_status; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_goal_status ON public.actions USING btree (goal_id, status);


--
-- Name: idx_goal_type; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_goal_type ON public.goals USING btree (goal_type);


--
-- Name: idx_inspiration_user_date; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_inspiration_user_date ON public.daily_inspirations USING btree (user_id, target_date);


--
-- Name: idx_intervention_type; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_intervention_type ON public.ai_interventions USING btree (intervention_type);


--
-- Name: idx_intervention_user; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_intervention_user ON public.ai_interventions USING btree (user_id);


--
-- Name: idx_invite_code; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_invite_code ON public.crew_invites USING btree (invite_code);


--
-- Name: idx_invite_workspace; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_invite_workspace ON public.crew_invites USING btree (workspace_id);


--
-- Name: idx_is_ai_generated; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_is_ai_generated ON public.goals USING btree (is_ai_generated);


--
-- Name: idx_is_public; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_is_public ON public.workspaces USING btree (is_public);


--
-- Name: idx_next_due; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_next_due ON public.actions USING btree (next_checkin_due);


--
-- Name: idx_notification_user_created; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_notification_user_created ON public.notifications USING btree (user_id, created_at);


--
-- Name: idx_personal_report_user; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_personal_report_user ON public.personal_reports USING btree (user_id, period_start);


--
-- Name: idx_race_result_goal; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_race_result_goal ON public.race_result_reports USING btree (goal_id);


--
-- Name: idx_ranking_type_period; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_ranking_type_period ON public.rankings USING btree (ranking_type, period_start);


--
-- Name: idx_ranking_workspace; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_ranking_workspace ON public.rankings USING btree (workspace_id);


--
-- Name: idx_rec_user_status; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_rec_user_status ON public.ai_recommendations USING btree (user_id, status);


--
-- Name: idx_task_action_date; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_task_action_date ON public.daily_checkin_tasks USING btree (action_id, task_date);


--
-- Name: idx_task_goal_date; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_task_goal_date ON public.daily_checkin_tasks USING btree (goal_id, task_date);


--
-- Name: idx_task_scheduled_status; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_task_scheduled_status ON public.delayed_race_tasks USING btree (scheduled_at, status);


--
-- Name: idx_task_user_date; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_task_user_date ON public.daily_checkin_tasks USING btree (user_id, task_date);


--
-- Name: idx_user_memory_user_status; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_user_memory_user_status ON public.user_memory USING btree (user_id, status);


--
-- Name: idx_user_situations_user_end; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_user_situations_user_end ON public.user_situations USING btree (user_id, end_date);


--
-- Name: idx_user_status; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_user_status ON public.actions USING btree (user_id, status);


--
-- Name: idx_wm_user; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_wm_user ON public.workspace_members USING btree (user_id);


--
-- Name: idx_wm_workspace; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_wm_workspace ON public.workspace_members USING btree (workspace_id);


--
-- Name: idx_workspace_type; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_workspace_type ON public.workspaces USING btree (workspace_type);


--
-- Name: uk_user_memory_fact_key; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_user_memory_fact_key ON public.user_memory USING btree (user_id, fact_key, COALESCE(goal_id, (0)::bigint)) WHERE (fact_key IS NOT NULL);


--
-- Name: uq_personal_report_period; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uq_personal_report_period ON public.personal_reports USING btree (user_id, report_type, period_start, COALESCE(goal_id, (0)::bigint));


--
-- Name: ai_event_log ai_event_log_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ai_event_log
    ADD CONSTRAINT ai_event_log_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(user_id) ON DELETE CASCADE;


--
-- Name: ai_feedback ai_feedback_event_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ai_feedback
    ADD CONSTRAINT ai_feedback_event_id_fkey FOREIGN KEY (event_id) REFERENCES public.ai_event_log(event_id) ON DELETE SET NULL;


--
-- Name: ai_feedback ai_feedback_memory_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ai_feedback
    ADD CONSTRAINT ai_feedback_memory_id_fkey FOREIGN KEY (memory_id) REFERENCES public.user_memory(memory_id) ON DELETE SET NULL;


--
-- Name: ai_feedback ai_feedback_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ai_feedback
    ADD CONSTRAINT ai_feedback_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(user_id) ON DELETE CASCADE;


--
-- Name: calendar_oauth_request calendar_oauth_request_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.calendar_oauth_request
    ADD CONSTRAINT calendar_oauth_request_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(user_id) ON DELETE CASCADE;


--
-- Name: calendar_schedule calendar_schedule_action_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.calendar_schedule
    ADD CONSTRAINT calendar_schedule_action_id_fkey FOREIGN KEY (action_id) REFERENCES public.actions(action_id) ON DELETE CASCADE;


--
-- Name: daily_briefings daily_briefings_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.daily_briefings
    ADD CONSTRAINT daily_briefings_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(user_id) ON DELETE CASCADE;


--
-- Name: daily_conditions daily_conditions_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.daily_conditions
    ADD CONSTRAINT daily_conditions_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(user_id) ON DELETE CASCADE;


--
-- Name: daily_checkin_tasks fk1ntkjuhd5qqj59wen6qx2t96c; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.daily_checkin_tasks
    ADD CONSTRAINT fk1ntkjuhd5qqj59wen6qx2t96c FOREIGN KEY (goal_id) REFERENCES public.goals(goal_id);


--
-- Name: user_contexts fk3gr29rppt0c1upjvwd56q4w0v; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.user_contexts
    ADD CONSTRAINT fk3gr29rppt0c1upjvwd56q4w0v FOREIGN KEY (user_id) REFERENCES public.users(user_id);


--
-- Name: daily_checkin_tasks fk3r0un0imsdv7eawoaccr2npsc; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.daily_checkin_tasks
    ADD CONSTRAINT fk3r0un0imsdv7eawoaccr2npsc FOREIGN KEY (user_id) REFERENCES public.users(user_id);


--
-- Name: feed_comments fk44q1u70jih5cfxtbbijw94ew; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.feed_comments
    ADD CONSTRAINT fk44q1u70jih5cfxtbbijw94ew FOREIGN KEY (user_id) REFERENCES public.users(user_id);


--
-- Name: checkin_reactions fk44qpwwobcjmpual4dtqcvdsy8; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.checkin_reactions
    ADD CONSTRAINT fk44qpwwobcjmpual4dtqcvdsy8 FOREIGN KEY (checkin_id) REFERENCES public.checkins(checkin_id);


--
-- Name: goals fk4bpa6ce0jolqdj3gm79yvy1is; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.goals
    ADD CONSTRAINT fk4bpa6ce0jolqdj3gm79yvy1is FOREIGN KEY (workspace_id) REFERENCES public.workspaces(workspace_id);


--
-- Name: workspaces fk57cjc8ra8ftubcgivb2jkwrd9; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.workspaces
    ADD CONSTRAINT fk57cjc8ra8ftubcgivb2jkwrd9 FOREIGN KEY (creator_id) REFERENCES public.users(user_id);


--
-- Name: workspace_members fk6vtnpc3eexk504u61uepn40p1; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.workspace_members
    ADD CONSTRAINT fk6vtnpc3eexk504u61uepn40p1 FOREIGN KEY (user_id) REFERENCES public.users(user_id);


--
-- Name: checkins fk81gcnk1emrj19gv3x67u4f8bx; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.checkins
    ADD CONSTRAINT fk81gcnk1emrj19gv3x67u4f8bx FOREIGN KEY (user_id) REFERENCES public.users(user_id);


--
-- Name: feed_reactions fk9vttemwri43t0ie9s7d2h7pxw; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.feed_reactions
    ADD CONSTRAINT fk9vttemwri43t0ie9s7d2h7pxw FOREIGN KEY (feed_id) REFERENCES public.feeds(feed_id);


--
-- Name: notifications fk9y21adhxn0ayjhfocscqox7bh; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.notifications
    ADD CONSTRAINT fk9y21adhxn0ayjhfocscqox7bh FOREIGN KEY (user_id) REFERENCES public.users(user_id);


--
-- Name: calendar_connection fk_calendar_connection_user; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.calendar_connection
    ADD CONSTRAINT fk_calendar_connection_user FOREIGN KEY (user_id) REFERENCES public.users(user_id) ON DELETE CASCADE;


--
-- Name: daily_checkin_tasks fka1au8q4bg5lx4foli8y0m9y6; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.daily_checkin_tasks
    ADD CONSTRAINT fka1au8q4bg5lx4foli8y0m9y6 FOREIGN KEY (action_id) REFERENCES public.actions(action_id);


--
-- Name: feeds fka4nmt7wyx9clm9okj61dgd1tw; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.feeds
    ADD CONSTRAINT fka4nmt7wyx9clm9okj61dgd1tw FOREIGN KEY (user_id) REFERENCES public.users(user_id);


--
-- Name: actions fkaosi6thbv4vs0p72wpnucb4s5; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.actions
    ADD CONSTRAINT fkaosi6thbv4vs0p72wpnucb4s5 FOREIGN KEY (goal_id) REFERENCES public.goals(goal_id);


--
-- Name: ai_recommendations fkawyie1nntxfgm46oh0tdk91q5; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ai_recommendations
    ADD CONSTRAINT fkawyie1nntxfgm46oh0tdk91q5 FOREIGN KEY (user_id) REFERENCES public.users(user_id);


--
-- Name: goals fkb1mp6ulyqkpcw6bc1a2mr7v1g; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.goals
    ADD CONSTRAINT fkb1mp6ulyqkpcw6bc1a2mr7v1g FOREIGN KEY (user_id) REFERENCES public.users(user_id);


--
-- Name: feed_comments fkbx1douocgfrlwqjunuvj4fbda; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.feed_comments
    ADD CONSTRAINT fkbx1douocgfrlwqjunuvj4fbda FOREIGN KEY (parent_comment_id) REFERENCES public.feed_comments(comment_id);


--
-- Name: feed_reactions fkccl5b0xrypnjjjff6eidf1ncj; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.feed_reactions
    ADD CONSTRAINT fkccl5b0xrypnjjjff6eidf1ncj FOREIGN KEY (user_id) REFERENCES public.users(user_id);


--
-- Name: ai_design_histories fkcdumja68882soaojxv2c3sah0; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ai_design_histories
    ADD CONSTRAINT fkcdumja68882soaojxv2c3sah0 FOREIGN KEY (user_id) REFERENCES public.users(user_id);


--
-- Name: user_activity_logs fkci4pq8q71xm6breqdpko42wrd; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.user_activity_logs
    ADD CONSTRAINT fkci4pq8q71xm6breqdpko42wrd FOREIGN KEY (user_id) REFERENCES public.users(user_id);


--
-- Name: aichat_message fke3m65xac7g7q5fvan0yxfa8ta; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.aichat_message
    ADD CONSTRAINT fke3m65xac7g7q5fvan0yxfa8ta FOREIGN KEY (session_id) REFERENCES public.aichat_session(id);


--
-- Name: checkin_comments fke56brjgag32uiqrbemyr48jp6; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.checkin_comments
    ADD CONSTRAINT fke56brjgag32uiqrbemyr48jp6 FOREIGN KEY (user_id) REFERENCES public.users(user_id);


--
-- Name: ai_design_histories fkf4mjflr405px4dxt1nplri35r; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ai_design_histories
    ADD CONSTRAINT fkf4mjflr405px4dxt1nplri35r FOREIGN KEY (goal_id) REFERENCES public.goals(goal_id);


--
-- Name: actions fkfsg3bsx5riuhmr7ilvqyuylpe; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.actions
    ADD CONSTRAINT fkfsg3bsx5riuhmr7ilvqyuylpe FOREIGN KEY (user_id) REFERENCES public.users(user_id);


--
-- Name: ai_interventions fkg1276vd9l6pjjph46q0jg9lkb; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ai_interventions
    ADD CONSTRAINT fkg1276vd9l6pjjph46q0jg9lkb FOREIGN KEY (user_id) REFERENCES public.users(user_id);


--
-- Name: daily_inspirations fkic29fv7496myxof82elnbqv92; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.daily_inspirations
    ADD CONSTRAINT fkic29fv7496myxof82elnbqv92 FOREIGN KEY (user_id) REFERENCES public.users(user_id);


--
-- Name: crew_notices fkj62l5obn1ahd9nesm2c5f9ikd; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.crew_notices
    ADD CONSTRAINT fkj62l5obn1ahd9nesm2c5f9ikd FOREIGN KEY (author_id) REFERENCES public.users(user_id);


--
-- Name: ai_recommendations fkkdgjk8rx3wuobb4d7n7rvke7r; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ai_recommendations
    ADD CONSTRAINT fkkdgjk8rx3wuobb4d7n7rvke7r FOREIGN KEY (intervention_id) REFERENCES public.ai_interventions(intervention_id);


--
-- Name: feeds fkl7apbjssuyjc3oso4e33y13mf; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.feeds
    ADD CONSTRAINT fkl7apbjssuyjc3oso4e33y13mf FOREIGN KEY (workspace_id) REFERENCES public.workspaces(workspace_id);


--
-- Name: checkin_comments fkle6ls3979rsw0p5bd684ovvba; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.checkin_comments
    ADD CONSTRAINT fkle6ls3979rsw0p5bd684ovvba FOREIGN KEY (checkin_id) REFERENCES public.checkins(checkin_id);


--
-- Name: checkins fklnr4wv8cnn5w95vecsghkmj8o; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.checkins
    ADD CONSTRAINT fklnr4wv8cnn5w95vecsghkmj8o FOREIGN KEY (action_id) REFERENCES public.actions(action_id);


--
-- Name: feed_comments fkn7r28qkiwh2mjgj95an5v8bx5; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.feed_comments
    ADD CONSTRAINT fkn7r28qkiwh2mjgj95an5v8bx5 FOREIGN KEY (feed_id) REFERENCES public.feeds(feed_id);


--
-- Name: delayed_race_tasks fknc4dbxsusqsfnlyy543cwkbeh; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.delayed_race_tasks
    ADD CONSTRAINT fknc4dbxsusqsfnlyy543cwkbeh FOREIGN KEY (user_id) REFERENCES public.users(user_id);


--
-- Name: rankings fknkvruad16sk16vo13g1b6bs6r; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.rankings
    ADD CONSTRAINT fknkvruad16sk16vo13g1b6bs6r FOREIGN KEY (workspace_id) REFERENCES public.workspaces(workspace_id);


--
-- Name: crew_invites fko1xmvxl0ebm9ito8m4s837omi; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.crew_invites
    ADD CONSTRAINT fko1xmvxl0ebm9ito8m4s837omi FOREIGN KEY (inviter_id) REFERENCES public.users(user_id);


--
-- Name: checkins fkpy1u8875nff4jtgfmosox6b2u; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.checkins
    ADD CONSTRAINT fkpy1u8875nff4jtgfmosox6b2u FOREIGN KEY (task_id) REFERENCES public.daily_checkin_tasks(task_id);


--
-- Name: feeds fkqcy41wjvm1cghn60tvn192bju; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.feeds
    ADD CONSTRAINT fkqcy41wjvm1cghn60tvn192bju FOREIGN KEY (checkin_id) REFERENCES public.checkins(checkin_id);


--
-- Name: crew_notices fkqnwjxit2qnpxxj5fvbqhu1l3w; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.crew_notices
    ADD CONSTRAINT fkqnwjxit2qnpxxj5fvbqhu1l3w FOREIGN KEY (workspace_id) REFERENCES public.workspaces(workspace_id);


--
-- Name: race_result_reports fkrrmyh3uyw1fyunuosr9eych5y; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.race_result_reports
    ADD CONSTRAINT fkrrmyh3uyw1fyunuosr9eych5y FOREIGN KEY (user_id) REFERENCES public.users(user_id);


--
-- Name: aichat_session fkry2flb2dvv8b0fr2vl89uanwq; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.aichat_session
    ADD CONSTRAINT fkry2flb2dvv8b0fr2vl89uanwq FOREIGN KEY (user_id) REFERENCES public.users(user_id);


--
-- Name: crew_invites fkstugejx9d2dhm4lcn0v9xh7sn; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.crew_invites
    ADD CONSTRAINT fkstugejx9d2dhm4lcn0v9xh7sn FOREIGN KEY (workspace_id) REFERENCES public.workspaces(workspace_id);


--
-- Name: race_result_reports fkt5ujqnhpnk6pnm6r8e9batc1k; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.race_result_reports
    ADD CONSTRAINT fkt5ujqnhpnk6pnm6r8e9batc1k FOREIGN KEY (goal_id) REFERENCES public.goals(goal_id);


--
-- Name: feeds fktdawl83y7ypswnj647hdth0ef; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.feeds
    ADD CONSTRAINT fktdawl83y7ypswnj647hdth0ef FOREIGN KEY (goal_id) REFERENCES public.goals(goal_id);


--
-- Name: workspace_members fkw9hq87n3rvq2c4j47qo78i5r; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.workspace_members
    ADD CONSTRAINT fkw9hq87n3rvq2c4j47qo78i5r FOREIGN KEY (workspace_id) REFERENCES public.workspaces(workspace_id);


--
-- Name: personal_reports personal_reports_goal_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.personal_reports
    ADD CONSTRAINT personal_reports_goal_id_fkey FOREIGN KEY (goal_id) REFERENCES public.goals(goal_id) ON DELETE CASCADE;


--
-- Name: personal_reports personal_reports_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.personal_reports
    ADD CONSTRAINT personal_reports_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(user_id) ON DELETE CASCADE;


--
-- Name: user_memory user_memory_goal_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.user_memory
    ADD CONSTRAINT user_memory_goal_id_fkey FOREIGN KEY (goal_id) REFERENCES public.goals(goal_id) ON DELETE CASCADE;


--
-- Name: user_memory user_memory_superseded_by_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.user_memory
    ADD CONSTRAINT user_memory_superseded_by_fkey FOREIGN KEY (superseded_by) REFERENCES public.user_memory(memory_id) ON DELETE SET NULL;


--
-- Name: user_memory user_memory_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.user_memory
    ADD CONSTRAINT user_memory_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(user_id) ON DELETE CASCADE;


--
-- Name: user_situations user_situations_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.user_situations
    ADD CONSTRAINT user_situations_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(user_id) ON DELETE CASCADE;


--
-- PostgreSQL database dump complete
--

