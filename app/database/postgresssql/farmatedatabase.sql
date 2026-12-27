--
-- PostgreSQL database dump
--

\restrict 84stSKzsJDsmbdvWYu3nOusZg2bIRkGqNfhOF84BVG0xngvncRK3UW2kj9duWLJ

-- Dumped from database version 18.6
-- Dumped by pg_dump version 18.6

-- Started on 2026-12-27 23:05:58

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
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
-- TOC entry 226 (class 1259 OID 16803)
-- Name: resource_requests; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.resource_requests (
    id integer NOT NULL,
    employee_id integer NOT NULL,
    item_name character varying(150) NOT NULL,
    quantity numeric(10,2) NOT NULL,
    unit character varying(30) NOT NULL,
    farm_area character varying(150),
    purpose text,
    status character varying(20) DEFAULT 'PENDING'::character varying NOT NULL,
    admin_remarks text,
    requested_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    reviewed_at timestamp without time zone,
    reviewed_by integer,
    CONSTRAINT valid_request_status CHECK (((status)::text = ANY ((ARRAY['PENDING'::character varying, 'APPROVED'::character varying, 'REJECTED'::character varying, 'PREPARING'::character varying, 'RELEASED'::character varying, 'COMPLETED'::character varying])::text[])))
);


ALTER TABLE public.resource_requests OWNER TO postgres;

--
-- TOC entry 225 (class 1259 OID 16802)
-- Name: resource_requests_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.resource_requests_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.resource_requests_id_seq OWNER TO postgres;

--
-- TOC entry 5052 (class 0 OID 0)
-- Dependencies: 225
-- Name: resource_requests_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.resource_requests_id_seq OWNED BY public.resource_requests.id;


--
-- TOC entry 224 (class 1259 OID 16787)
-- Name: stock; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.stock (
    stock_id integer NOT NULL,
    item_name character varying(100) NOT NULL,
    quantity integer DEFAULT 0 NOT NULL,
    unit character varying(20),
    category_id integer NOT NULL
);


ALTER TABLE public.stock OWNER TO postgres;

--
-- TOC entry 222 (class 1259 OID 16777)
-- Name: stock_category; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.stock_category (
    category_id integer NOT NULL,
    category_name character varying(50) NOT NULL
);


ALTER TABLE public.stock_category OWNER TO postgres;

--
-- TOC entry 221 (class 1259 OID 16776)
-- Name: stock_category_category_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

ALTER TABLE public.stock_category ALTER COLUMN category_id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.stock_category_category_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- TOC entry 223 (class 1259 OID 16786)
-- Name: stock_stock_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

ALTER TABLE public.stock ALTER COLUMN stock_id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.stock_stock_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- TOC entry 220 (class 1259 OID 16706)
-- Name: users; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.users (
    id integer NOT NULL,
    username character varying(50) NOT NULL,
    password text CONSTRAINT users_password_hash_not_null NOT NULL,
    role character varying(20) NOT NULL,
    status character varying(20) DEFAULT 'ACTIVE'::character varying NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);


ALTER TABLE public.users OWNER TO postgres;

--
-- TOC entry 219 (class 1259 OID 16705)
-- Name: users_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.users_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.users_id_seq OWNER TO postgres;

--
-- TOC entry 5053 (class 0 OID 0)
-- Dependencies: 219
-- Name: users_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.users_id_seq OWNED BY public.users.id;


--
-- TOC entry 4875 (class 2604 OID 16806)
-- Name: resource_requests id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.resource_requests ALTER COLUMN id SET DEFAULT nextval('public.resource_requests_id_seq'::regclass);


--
-- TOC entry 4871 (class 2604 OID 16709)
-- Name: users id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.users ALTER COLUMN id SET DEFAULT nextval('public.users_id_seq'::regclass);


--
-- TOC entry 5046 (class 0 OID 16803)
-- Dependencies: 226
-- Data for Name: resource_requests; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.resource_requests (id, employee_id, item_name, quantity, unit, farm_area, purpose, status, admin_remarks, requested_at, reviewed_at, reviewed_by) FROM stdin;
6	2	Hloid	12.00	mL	Maramag	Wait	REJECTED	Joke	2026-10-27 22:42:11.747653	\N	\N
12	2	Jasmine	450.00	mL	\N	\N	PENDING	\N	2026-12-14 11:42:58.777197	\N	\N
\.


--
-- TOC entry 5044 (class 0 OID 16787)
-- Dependencies: 224
-- Data for Name: stock; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.stock (stock_id, item_name, quantity, unit, category_id) FROM stdin;
1	Urea	50	sacks	1
2	Organic Compost	60	sacks	1
3	Muriate of Potash	25	sacks	1
4	Ammonium Sulfate	30	sacks	1
5	Complete Fertilizer (14-14-14)	40	sacks	1
6	Urea (46-0-0)	50	sacks	1
7	Okra Seeds	25	packs	2
8	Eggplant Seeds	15	packs	2
9	Tomato Seeds	20	packs	2
10	Corn Seeds (Hybrid)	80	kg	2
11	Rice Seeds (Certified)	100	kg	2
12	Atrazine	10	liters	3
13	Pretilachlor	10	liters	3
14	Butachlor	12	liters	3
15	2,4-D Amine	15	liters	3
16	Glyphosate	20	liters	3
17	Mancozeb (Fungicide)	20	kg	4
18	Neem Oil (Organic)	15	liters	4
19	Lambda-cyhalothrin	12	liters	4
20	Imidacloprid	10	liters	4
21	Cypermethrin	18	liters	4
22	Sickle	20	pcs	5
23	Pruning Shears	18	pcs	5
24	Garden Rake	15	pcs	5
25	Shovel	20	pcs	5
26	Bolo / Machete	25	pcs	5
27	Hand Hoe	30	pcs	5
28	Grass Trimmer	5	units	6
29	Rice Thresher	2	units	6
30	Water Pump	4	units	6
31	Knapsack Sprayer	10	units	6
32	Hand Tractor	3	units	6
33	Raincoat	15	pcs	7
34	Chemical Apron	12	pcs	7
35	Safety Goggles	25	pcs	7
36	Face Mask	100	pcs	7
37	Work Gloves	40	pairs	7
38	Rubber Boots	20	pairs	7
39	Gate Valve	25	pcs	8
40	Garden Hose (20 m)	15	rolls	8
41	Sprinkler Head	40	pcs	8
42	Drip Tape	20	rolls	8
43	PVC Pipe (1/2 inch)	50	pcs	8
44	Poultry Water Drinker	25	pcs	9
45	Deworming Tablets	30	boxes	9
46	Veterinary Vitamins	20	bottles	9
47	Pig Feed	35	sacks	9
48	Chicken Feed (Starter)	40	sacks	9
49	Tarpaulin	8	pcs	10
50	Storage Bin	15	pcs	10
51	Empty Sacks	200	pcs	10
52	Twine	20	rolls	10
53	Plastic Mulch	10	rolls	10
56	Super Man Fertilizer	200	mL	1
\.


--
-- TOC entry 5042 (class 0 OID 16777)
-- Dependencies: 222
-- Data for Name: stock_category; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.stock_category (category_id, category_name) FROM stdin;
1	Fertilizers
2	Seeds
3	Herbicides
4	Insecticides / Pesticides
5	Farm Tools
6	Farm Equipment
7	Personal Protective Equipment (PPE)
8	Irrigation Supplies
9	Animal / Livestock Supplies
10	Other Farm Supplies
\.


--
-- TOC entry 5040 (class 0 OID 16706)
-- Dependencies: 220
-- Data for Name: users; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.users (id, username, password, role, status, created_at) FROM stdin;
1	admin01	admin123	ADMIN	ACTIVE	2026-10-08 22:33:11.559699
2	Farmer01	Farmer123	employee	ACTIVE	2026-10-09 15:11:34.024735
4	Farmer02	Farmer456	employee	ACTIVE	2026-10-25 15:43:52.333659
6	Juan	123	employee	ACTIVE	2026-12-13 16:32:34.921282
\.


--
-- TOC entry 5054 (class 0 OID 0)
-- Dependencies: 225
-- Name: resource_requests_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.resource_requests_id_seq', 12, true);


--
-- TOC entry 5055 (class 0 OID 0)
-- Dependencies: 221
-- Name: stock_category_category_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.stock_category_category_id_seq', 10, true);


--
-- TOC entry 5056 (class 0 OID 0)
-- Dependencies: 223
-- Name: stock_stock_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.stock_stock_id_seq', 56, true);


--
-- TOC entry 5057 (class 0 OID 0)
-- Dependencies: 219
-- Name: users_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.users_id_seq', 6, true);


--
-- TOC entry 4890 (class 2606 OID 16819)
-- Name: resource_requests resource_requests_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.resource_requests
    ADD CONSTRAINT resource_requests_pkey PRIMARY KEY (id);


--
-- TOC entry 4884 (class 2606 OID 16785)
-- Name: stock_category stock_category_category_name_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.stock_category
    ADD CONSTRAINT stock_category_category_name_key UNIQUE (category_name);


--
-- TOC entry 4886 (class 2606 OID 16783)
-- Name: stock_category stock_category_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.stock_category
    ADD CONSTRAINT stock_category_pkey PRIMARY KEY (category_id);


--
-- TOC entry 4888 (class 2606 OID 16796)
-- Name: stock stock_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.stock
    ADD CONSTRAINT stock_pkey PRIMARY KEY (stock_id);


--
-- TOC entry 4880 (class 2606 OID 16720)
-- Name: users users_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_pkey PRIMARY KEY (id);


--
-- TOC entry 4882 (class 2606 OID 16722)
-- Name: users users_username_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_username_key UNIQUE (username);


--
-- TOC entry 4891 (class 2606 OID 16797)
-- Name: stock fk_stock_category; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.stock
    ADD CONSTRAINT fk_stock_category FOREIGN KEY (category_id) REFERENCES public.stock_category(category_id) ON UPDATE CASCADE ON DELETE RESTRICT;


-- Completed on 2026-12-27 23:05:59

--
-- PostgreSQL database dump complete
--

\unrestrict 84stSKzsJDsmbdvWYu3nOusZg2bIRkGqNfhOF84BVG0xngvncRK3UW2kj9duWLJ

