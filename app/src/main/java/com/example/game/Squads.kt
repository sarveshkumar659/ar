package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.R

object Squads {
    val ALL_MAP: Map<SquadId, SquadConfig> = mapOf(
        SquadId.MI to SquadConfig(
            id = SquadId.MI,
            name = "Mumbai Indians",
            shortName = "MI",
            city = "Mumbai",
            venue = "Wankhede Stadium, Mumbai",
            motto = "Duniya Hila Denge",
            specialtyLabel = "+12% Lofted Power · Death-Over Finishers",
            portraitResId = R.drawable.face_mi_captain,
            primaryColor = Color(0xFF004BA0),
            secondaryColor = Color(0xFFD1AB3E),
            jerseyColorHex = 0x004BA0,
            accentColorHex = 0xD1AB3E,
            padsColorHex = 0x002D62,
            helmetColorHex = 0x003373,
            sweetSpotBonus = 0.002f,
            powerMultiplier = 1.12f,
            batters = listOf(
                PlayerProfile("mi-1", "Rohit Sharma", "Hitman Opener", BattingHand.RHB, 1.14f, 0.01f, 0xC68B59, BeardStyle.FULL, true),
                PlayerProfile("mi-2", "Ryan Rickelton", "Aggressive Keeper", BattingHand.LHB, 1.07f, 0.01f, 0xE3B18C, BeardStyle.STUBBLE),
                PlayerProfile("mi-3", "Suryakumar Yadav", "360 Maestro", BattingHand.RHB, 1.12f, 0.018f, 0xB97D4B, BeardStyle.FULL),
                PlayerProfile("mi-4", "Tilak Varma", "Middle Dynamo", BattingHand.LHB, 1.06f, 0.014f, 0xA66E43, BeardStyle.STUBBLE),
                PlayerProfile("mi-5", "Hardik Pandya", "Captain Finisher", BattingHand.RHB, 1.18f, 0.0f, 0x9F643A, BeardStyle.GOATEE),
                PlayerProfile("mi-6", "Naman Dhir", "Clean Striker", BattingHand.RHB, 1.05f, 0.004f, 0xC48B5C, BeardStyle.STUBBLE)
            ),
            impactPlayer = PlayerProfile("mi-imp", "Will Jacks", "Impact Slogger", BattingHand.RHB, 1.2f, 0.012f, 0xE8BA95, BeardStyle.STUBBLE),
            bowlers = listOf(
                BowlerProfile("mi-b1", "Jasprit Bumrah", "Lethal Yorker Pace", 146, listOf(DeliveryKind.FAST_YORKER, DeliveryKind.SLOW_CUTTER, DeliveryKind.SEAM_GOOD, DeliveryKind.BOUNCER), 0xA86C3E, BeardStyle.FULL),
                BowlerProfile("mi-b2", "Trent Boult", "Powerplay Swing", 139, listOf(DeliveryKind.SEAM_GOOD, DeliveryKind.FAST_YORKER, DeliveryKind.BOUNCER, DeliveryKind.SLOW_CUTTER), 0xE0AC82, BeardStyle.STUBBLE),
                BowlerProfile("mi-b3", "Mitchell Santner", "Left-Arm Spin", 92, listOf(DeliveryKind.OFF_SPIN, DeliveryKind.SLOW_CUTTER, DeliveryKind.OFF_SPIN, DeliveryKind.SEAM_GOOD), 0xE5B28C, BeardStyle.STUBBLE)
            )
        ),
        SquadId.CSK to SquadConfig(
            id = SquadId.CSK,
            name = "Chennai Super Kings",
            shortName = "CSK",
            city = "Chennai",
            venue = "MA Chidambaram Stadium, Chennai",
            motto = "Whistle Podu",
            specialtyLabel = "+18% Sweet-Spot Window · Ice-Cool Finishers",
            portraitResId = R.drawable.face_csk_finisher,
            primaryColor = Color(0xFFFDB913),
            secondaryColor = Color(0xFF00539F),
            jerseyColorHex = 0xFDB913,
            accentColorHex = 0x00539F,
            padsColorHex = 0xF8FAFC,
            helmetColorHex = 0xD97706,
            sweetSpotBonus = 0.014f,
            powerMultiplier = 1.05f,
            batters = listOf(
                PlayerProfile("csk-1", "Ruturaj Gaikwad", "Classical Captain", BattingHand.RHB, 1.05f, 0.024f, 0xB97D4B, BeardStyle.FULL),
                PlayerProfile("csk-2", "Devon Conway", "Gap Accumulator", BattingHand.LHB, 1.02f, 0.022f, 0xE6B58F, BeardStyle.STUBBLE),
                PlayerProfile("csk-3", "Rachin Ravindra", "Stroke Maker", BattingHand.LHB, 1.06f, 0.016f, 0xC68B59, BeardStyle.STUBBLE),
                PlayerProfile("csk-4", "Shivam Dube", "Spin Destroyer", BattingHand.LHB, 1.18f, 0.002f, 0xB87E52, BeardStyle.FULL),
                PlayerProfile("csk-5", "Ravindra Jadeja", "Clutch All-Rounder", BattingHand.LHB, 1.08f, 0.012f, 0xA66E43, BeardStyle.FULL),
                PlayerProfile("csk-6", "MS Dhoni", "Legendary Finisher", BattingHand.RHB, 1.2f, 0.02f, 0x9F643A, BeardStyle.FULL, true)
            ),
            impactPlayer = PlayerProfile("csk-imp", "MS Dhoni (Promoted)", "Impact Helicopter", BattingHand.RHB, 1.24f, 0.022f, 0x9F643A, BeardStyle.FULL, true),
            bowlers = listOf(
                BowlerProfile("csk-b1", "Matheesha Pathirana", "Slinga Yorker Pace", 148, listOf(DeliveryKind.FAST_YORKER, DeliveryKind.SLOW_CUTTER, DeliveryKind.BOUNCER, DeliveryKind.FAST_YORKER), 0x8D5524, BeardStyle.STUBBLE),
                BowlerProfile("csk-b2", "Khaleel Ahmed", "Left-Arm Seam", 138, listOf(DeliveryKind.SEAM_GOOD, DeliveryKind.BOUNCER, DeliveryKind.SLOW_CUTTER, DeliveryKind.FAST_YORKER), 0xB97D4B, BeardStyle.FULL),
                BowlerProfile("csk-b3", "Noor Ahmad", "Wrist Spin Guile", 93, listOf(DeliveryKind.OFF_SPIN, DeliveryKind.SLOW_CUTTER, DeliveryKind.OFF_SPIN, DeliveryKind.SEAM_GOOD), 0xC48B5C, BeardStyle.STUBBLE)
            )
        ),
        SquadId.RCB to SquadConfig(
            id = SquadId.RCB,
            name = "Royal Challengers Bengaluru",
            shortName = "RCB",
            city = "Bengaluru",
            venue = "M. Chinnaswamy Stadium, Bengaluru",
            motto = "Play Bold",
            specialtyLabel = "+15% Strike Power · Chinnaswamy Six-Hitters",
            portraitResId = R.drawable.face_rcb_batter,
            primaryColor = Color(0xFFD91E2A),
            secondaryColor = Color(0xFFEAB308),
            jerseyColorHex = 0xC81E2B,
            accentColorHex = 0xEAB308,
            padsColorHex = 0x0F172A,
            helmetColorHex = 0x111827,
            sweetSpotBonus = 0.004f,
            powerMultiplier = 1.15f,
            batters = listOf(
                PlayerProfile("rcb-1", "Virat Kohli", "Chase Master", BattingHand.RHB, 1.1f, 0.025f, 0xC68B59, BeardStyle.FULL),
                PlayerProfile("rcb-2", "Phil Salt", "Powerplay Blitz", BattingHand.RHB, 1.15f, 0.004f, 0xE8B996, BeardStyle.STUBBLE),
                PlayerProfile("rcb-3", "Rajat Patidar", "Spin Enforcer", BattingHand.RHB, 1.12f, 0.012f, 0xB97D4B, BeardStyle.FULL),
                PlayerProfile("rcb-4", "Liam Livingstone", "Massive Six Hitter", BattingHand.RHB, 1.2f, -0.004f, 0xE5B28C, BeardStyle.STUBBLE),
                PlayerProfile("rcb-5", "Jitesh Sharma", "Finisher Keeper", BattingHand.RHB, 1.1f, 0.006f, 0xA66E43, BeardStyle.FULL),
                PlayerProfile("rcb-6", "Tim David", "Death Slogger", BattingHand.RHB, 1.18f, 0.0f, 0xDFA781, BeardStyle.STUBBLE)
            ),
            impactPlayer = PlayerProfile("rcb-imp", "Devdutt Padikkal", "Impact Top-Order", BattingHand.LHB, 1.14f, 0.018f, 0xB87E52, BeardStyle.STUBBLE),
            bowlers = listOf(
                BowlerProfile("rcb-b1", "Josh Hazlewood", "Hard-Length Seam", 141, listOf(DeliveryKind.SEAM_GOOD, DeliveryKind.BOUNCER, DeliveryKind.FAST_YORKER, DeliveryKind.SLOW_CUTTER), 0xDFA982, BeardStyle.STUBBLE),
                BowlerProfile("rcb-b2", "Bhuvneshwar Kumar", "Swing & Knuckleball", 134, listOf(DeliveryKind.SEAM_GOOD, DeliveryKind.SLOW_CUTTER, DeliveryKind.FAST_YORKER, DeliveryKind.SEAM_GOOD), 0xB97D4B, BeardStyle.STUBBLE),
                BowlerProfile("rcb-b3", "Krunal Pandya", "Darting Left-Arm Spin", 95, listOf(DeliveryKind.OFF_SPIN, DeliveryKind.SLOW_CUTTER, DeliveryKind.OFF_SPIN, DeliveryKind.SEAM_GOOD), 0xA86C3E, BeardStyle.FULL)
            )
        ),
        SquadId.KKR to SquadConfig(
            id = SquadId.KKR,
            name = "Kolkata Knight Riders",
            shortName = "KKR",
            city = "Kolkata",
            venue = "Eden Gardens, Kolkata",
            motto = "Korbo Lorbo Jeetbo",
            specialtyLabel = "+10% Power & +10% Timing · Eden Thrashers",
            portraitResId = R.drawable.face_kkr_allrounder,
            primaryColor = Color(0xFF5B21B6),
            secondaryColor = Color(0xFFF4C430),
            jerseyColorHex = 0x3B1D6E,
            accentColorHex = 0xF4C430,
            padsColorHex = 0x2E1065,
            helmetColorHex = 0x4C1D95,
            sweetSpotBonus = 0.009f,
            powerMultiplier = 1.10f,
            batters = listOf(
                PlayerProfile("kkr-1", "Sunil Narine", "Pinch Opener", BattingHand.LHB, 1.16f, 0.002f, 0x8D5524, BeardStyle.GOATEE),
                PlayerProfile("kkr-2", "Quinton de Kock", "Keeper Striker", BattingHand.LHB, 1.09f, 0.015f, 0xE6B58F, BeardStyle.STUBBLE),
                PlayerProfile("kkr-3", "Ajinkya Rahane", "Captain Tactician", BattingHand.RHB, 1.02f, 0.022f, 0xB97D4B, BeardStyle.STUBBLE),
                PlayerProfile("kkr-4", "Venkatesh Iyer", "Attacking Left-Hander", BattingHand.LHB, 1.11f, 0.01f, 0xA66E43, BeardStyle.FULL),
                PlayerProfile("kkr-5", "Rinku Singh", "Last-Over Hero", BattingHand.LHB, 1.17f, 0.014f, 0xB87E52, BeardStyle.STUBBLE),
                PlayerProfile("kkr-6", "Andre Russell", "Dre Russ Powerhouse", BattingHand.RHB, 1.24f, -0.004f, 0x6F431D, BeardStyle.FULL)
            ),
            impactPlayer = PlayerProfile("kkr-imp", "Angkrish Raghuvanshi", "Impact Stylist", BattingHand.RHB, 1.13f, 0.018f, 0xC68B59, BeardStyle.STUBBLE),
            bowlers = listOf(
                BowlerProfile("kkr-b1", "Harshit Rana", "Hit-the-Deck Pace", 143, listOf(DeliveryKind.BOUNCER, DeliveryKind.SLOW_CUTTER, DeliveryKind.SEAM_GOOD, DeliveryKind.FAST_YORKER), 0xC48B5C, BeardStyle.FULL),
                BowlerProfile("kkr-b2", "Varun Chakaravarthy", "Mystery Carrom Ball", 94, listOf(DeliveryKind.OFF_SPIN, DeliveryKind.SLOW_CUTTER, DeliveryKind.OFF_SPIN, DeliveryKind.FAST_YORKER), 0xA86C3E, BeardStyle.FULL),
                BowlerProfile("kkr-b3", "Spencer Johnson", "Left-Arm Express", 145, listOf(DeliveryKind.FAST_YORKER, DeliveryKind.BOUNCER, DeliveryKind.SEAM_GOOD, DeliveryKind.SLOW_CUTTER), 0xE3B18C, BeardStyle.STUBBLE)
            )
        ),
        SquadId.SRH to SquadConfig(
            id = SquadId.SRH,
            name = "Sunrisers Hyderabad",
            shortName = "SRH",
            city = "Hyderabad",
            venue = "Rajiv Gandhi Intl Stadium, Hyderabad",
            motto = "Orange Army Rise Up",
            specialtyLabel = "+18% Powerplay Blitz · Ultra-Aggressive Openers",
            portraitResId = R.drawable.face_srh_batter,
            primaryColor = Color(0xFFFF6B00),
            secondaryColor = Color(0xFF1E293B),
            jerseyColorHex = 0xFF6B00,
            accentColorHex = 0x111827,
            padsColorHex = 0x0F172A,
            helmetColorHex = 0xEA580C,
            sweetSpotBonus = 0.002f,
            powerMultiplier = 1.18f,
            batters = listOf(
                PlayerProfile("srh-1", "Travis Head", "Powerplay Destroyer", BattingHand.LHB, 1.2f, 0.008f, 0xE6B58F, BeardStyle.FULL),
                PlayerProfile("srh-2", "Abhishek Sharma", "Six-Hitting Opener", BattingHand.LHB, 1.18f, 0.006f, 0xC68B59, BeardStyle.STUBBLE),
                PlayerProfile("srh-3", "Ishan Kishan", "Keeper Attacker", BattingHand.LHB, 1.12f, 0.01f, 0xB97D4B, BeardStyle.STUBBLE),
                PlayerProfile("srh-4", "Nitish Kumar Reddy", "All-Round Striker", BattingHand.RHB, 1.09f, 0.012f, 0xA66E43, BeardStyle.FULL),
                PlayerProfile("srh-5", "Heinrich Klaasen", "Spin Demolition", BattingHand.RHB, 1.24f, 0.004f, 0xE3B18C, BeardStyle.FULL),
                PlayerProfile("srh-6", "Aniket Verma", "Late-Over Finisher", BattingHand.RHB, 1.1f, 0.005f, 0xB87E52, BeardStyle.STUBBLE)
            ),
            impactPlayer = PlayerProfile("srh-imp", "Abhinav Manohar", "Impact Six-Hitter", BattingHand.RHB, 1.17f, 0.008f, 0xA86C3E, BeardStyle.FULL),
            bowlers = listOf(
                BowlerProfile("srh-b1", "Pat Cummins", "Captain Express Pace", 143, listOf(DeliveryKind.BOUNCER, DeliveryKind.SEAM_GOOD, DeliveryKind.SLOW_CUTTER, DeliveryKind.FAST_YORKER), 0xE0AC82, BeardStyle.STUBBLE),
                BowlerProfile("srh-b2", "Mohammed Shami", "Upright Seam", 141, listOf(DeliveryKind.SEAM_GOOD, DeliveryKind.FAST_YORKER, DeliveryKind.BOUNCER, DeliveryKind.SEAM_GOOD), 0xB97D4B, BeardStyle.FULL),
                BowlerProfile("srh-b3", "Harshal Patel", "Deceptive Slower Ball", 126, listOf(DeliveryKind.SLOW_CUTTER, DeliveryKind.FAST_YORKER, DeliveryKind.SLOW_CUTTER, DeliveryKind.SEAM_GOOD), 0xA86C3E, BeardStyle.FULL)
            )
        ),
        SquadId.RR to SquadConfig(
            id = SquadId.RR,
            name = "Rajasthan Royals",
            shortName = "RR",
            city = "Jaipur",
            venue = "Sawai Mansingh Stadium, Jaipur",
            motto = "Halla Bol",
            specialtyLabel = "+14% Sweet-Spot Timing · Fearless Stroke Makers",
            portraitResId = R.drawable.face_rr_captain,
            primaryColor = Color(0xFFEA1A85),
            secondaryColor = Color(0xFF1E3A8A),
            jerseyColorHex = 0xEA1A85,
            accentColorHex = 0x1E3A8A,
            padsColorHex = 0x1E3A8A,
            helmetColorHex = 0xBE185D,
            sweetSpotBonus = 0.012f,
            powerMultiplier = 1.10f,
            batters = listOf(
                PlayerProfile("rr-1", "Yashasvi Jaiswal", "Fearless Opener", BattingHand.LHB, 1.15f, 0.014f, 0xC68B59, BeardStyle.STUBBLE),
                PlayerProfile("rr-2", "Sanju Samson", "Captain Stylist", BattingHand.RHB, 1.14f, 0.018f, 0xA66E43, BeardStyle.FULL),
                PlayerProfile("rr-3", "Riyan Parag", "Middle-Over Enforcer", BattingHand.RHB, 1.11f, 0.012f, 0xB97D4B, BeardStyle.STUBBLE),
                PlayerProfile("rr-4", "Dhruv Jurel", "Ice-Cool Finisher", BattingHand.RHB, 1.07f, 0.016f, 0xC48B5C, BeardStyle.STUBBLE),
                PlayerProfile("rr-5", "Shimron Hetmyer", "Death-Over Blaster", BattingHand.LHB, 1.2f, 0.002f, 0x6F431D, BeardStyle.GOATEE),
                PlayerProfile("rr-6", "Nitish Rana", "Spin Attack Leftie", BattingHand.LHB, 1.08f, 0.01f, 0xC68B59, BeardStyle.FULL)
            ),
            impactPlayer = PlayerProfile("rr-imp", "Shubham Dubey", "Impact Finisher", BattingHand.LHB, 1.16f, 0.012f, 0xB87E52, BeardStyle.STUBBLE),
            bowlers = listOf(
                BowlerProfile("rr-b1", "Jofra Archer", "Express Heat 150+", 149, listOf(DeliveryKind.BOUNCER, DeliveryKind.FAST_YORKER, DeliveryKind.SEAM_GOOD, DeliveryKind.BOUNCER), 0x6F431D, BeardStyle.GOATEE),
                BowlerProfile("rr-b2", "Sandeep Sharma", "Swing & Knuckle", 129, listOf(DeliveryKind.SEAM_GOOD, DeliveryKind.SLOW_CUTTER, DeliveryKind.FAST_YORKER, DeliveryKind.SEAM_GOOD), 0xB97D4B, BeardStyle.FULL),
                BowlerProfile("rr-b3", "Wanindu Hasaranga", "Googly Specialist", 91, listOf(DeliveryKind.OFF_SPIN, DeliveryKind.SLOW_CUTTER, DeliveryKind.OFF_SPIN, DeliveryKind.SEAM_GOOD), 0x9F643A, BeardStyle.FULL)
            )
        ),
        SquadId.GT to SquadConfig(
            id = SquadId.GT,
            name = "Gujarat Titans",
            shortName = "GT",
            city = "Ahmedabad",
            venue = "Narendra Modi Stadium, Ahmedabad",
            motto = "Aava De",
            specialtyLabel = "+16% Timing Cushion · Classical Chase Masters",
            portraitResId = R.drawable.face_gt_captain,
            primaryColor = Color(0xFF1C2D4E),
            secondaryColor = Color(0xFFD4AF37),
            jerseyColorHex = 0x1C2D4E,
            accentColorHex = 0xD4AF37,
            padsColorHex = 0x0F172A,
            helmetColorHex = 0x162440,
            sweetSpotBonus = 0.015f,
            powerMultiplier = 1.07f,
            batters = listOf(
                PlayerProfile("gt-1", "Shubman Gill", "Prince Captain", BattingHand.RHB, 1.1f, 0.025f, 0xC68B59, BeardStyle.STUBBLE),
                PlayerProfile("gt-2", "Sai Sudharsan", "Anchor Run-Machine", BattingHand.LHB, 1.05f, 0.024f, 0xB97D4B, BeardStyle.STUBBLE),
                PlayerProfile("gt-3", "Jos Buttler", "360 Keeper Blitz", BattingHand.RHB, 1.18f, 0.012f, 0xE6B58F, BeardStyle.STUBBLE),
                PlayerProfile("gt-4", "Washington Sundar", "Balanced Leftie", BattingHand.LHB, 1.04f, 0.016f, 0xA66E43, BeardStyle.STUBBLE),
                PlayerProfile("gt-5", "Shahrukh Khan", "Muscle Finisher", BattingHand.RHB, 1.16f, 0.004f, 0xB87E52, BeardStyle.FULL),
                PlayerProfile("gt-6", "Rahul Tewatia", "Last-Over Iceman", BattingHand.LHB, 1.19f, 0.01f, 0xC48B5C, BeardStyle.FULL)
            ),
            impactPlayer = PlayerProfile("gt-imp", "Sherfane Rutherford", "Impact Powerhouse", BattingHand.LHB, 1.2f, 0.006f, 0x7C4922, BeardStyle.FULL),
            bowlers = listOf(
                BowlerProfile("gt-b1", "Kagiso Rabada", "Skiddy Express Seam", 145, listOf(DeliveryKind.BOUNCER, DeliveryKind.FAST_YORKER, DeliveryKind.SEAM_GOOD, DeliveryKind.SLOW_CUTTER), 0x6F431D, BeardStyle.STUBBLE),
                BowlerProfile("gt-b2", "Mohammed Siraj", "New-Ball Wobble Seam", 142, listOf(DeliveryKind.SEAM_GOOD, DeliveryKind.BOUNCER, DeliveryKind.FAST_YORKER, DeliveryKind.SEAM_GOOD), 0xB97D4B, BeardStyle.FULL),
                BowlerProfile("gt-b3", "Rashid Khan", "Rapid Leg-Spin", 97, listOf(DeliveryKind.OFF_SPIN, DeliveryKind.SLOW_CUTTER, DeliveryKind.OFF_SPIN, DeliveryKind.FAST_YORKER), 0xC48B5C, BeardStyle.STUBBLE)
            )
        ),
        SquadId.DC to SquadConfig(
            id = SquadId.DC,
            name = "Delhi Capitals",
            shortName = "DC",
            city = "Delhi",
            venue = "Arun Jaitley Stadium, Delhi",
            motto = "Roar Macha",
            specialtyLabel = "+13% Power & Crisp Gap Finding · Kotla Flyers",
            portraitResId = R.drawable.face_dc_captain,
            primaryColor = Color(0xFF004C97),
            secondaryColor = Color(0xFFEF3340),
            jerseyColorHex = 0x004C97,
            accentColorHex = 0xEF3340,
            padsColorHex = 0x003366,
            helmetColorHex = 0x003D7A,
            sweetSpotBonus = 0.008f,
            powerMultiplier = 1.13f,
            batters = listOf(
                PlayerProfile("dc-1", "KL Rahul", "Classy Anchor", BattingHand.RHB, 1.1f, 0.022f, 0xB97D4B, BeardStyle.FULL),
                PlayerProfile("dc-2", "Jake Fraser-McGurk", "Ultra-Blitz Opener", BattingHand.RHB, 1.22f, -0.004f, 0xE6B58F, BeardStyle.STUBBLE),
                PlayerProfile("dc-3", "Faf du Plessis", "Experienced Stylist", BattingHand.RHB, 1.11f, 0.015f, 0xE3B18C, BeardStyle.STUBBLE),
                PlayerProfile("dc-4", "Tristan Stubbs", "360 Power Finisher", BattingHand.RHB, 1.19f, 0.006f, 0xE0AC82, BeardStyle.STUBBLE),
                PlayerProfile("dc-5", "Axar Patel", "Captain All-Rounder", BattingHand.LHB, 1.09f, 0.014f, 0xA66E43, BeardStyle.FULL),
                PlayerProfile("dc-6", "Ashutosh Sharma", "Ramp & Six Finisher", BattingHand.RHB, 1.16f, 0.005f, 0xC48B5C, BeardStyle.STUBBLE)
            ),
            impactPlayer = PlayerProfile("dc-imp", "Sameer Rizvi", "Impact Spin Hitter", BattingHand.RHB, 1.15f, 0.01f, 0xB87E52, BeardStyle.STUBBLE),
            bowlers = listOf(
                BowlerProfile("dc-b1", "Mitchell Starc", "Left-Arm Toe-Crusher", 147, listOf(DeliveryKind.FAST_YORKER, DeliveryKind.BOUNCER, DeliveryKind.SEAM_GOOD, DeliveryKind.FAST_YORKER), 0xE5B28C, BeardStyle.STUBBLE),
                BowlerProfile("dc-b2", "Kuldeep Yadav", "Left-Arm Wrist Spin", 89, listOf(DeliveryKind.OFF_SPIN, DeliveryKind.SLOW_CUTTER, DeliveryKind.OFF_SPIN, DeliveryKind.SEAM_GOOD), 0xB97D4B, BeardStyle.STUBBLE),
                BowlerProfile("dc-b3", "T. Natarajan", "Yorker Specialist", 136, listOf(DeliveryKind.FAST_YORKER, DeliveryKind.SLOW_CUTTER, DeliveryKind.FAST_YORKER, DeliveryKind.SEAM_GOOD), 0x9F643A, BeardStyle.FULL)
            )
        ),
        SquadId.PBKS to SquadConfig(
            id = SquadId.PBKS,
            name = "Punjab Kings",
            shortName = "PBKS",
            city = "Mullanpur",
            venue = "PCA New Stadium, Mullanpur",
            motto = "Sadda Punjab",
            specialtyLabel = "+16% Lofted Six Power · Big-Show Hitters",
            portraitResId = R.drawable.face_pbks_captain,
            primaryColor = Color(0xFFDC2626),
            secondaryColor = Color(0xFFFACC15),
            jerseyColorHex = 0xDC2626,
            accentColorHex = 0xFACC15,
            padsColorHex = 0x7F1D1D,
            helmetColorHex = 0xB91C1C,
            sweetSpotBonus = 0.005f,
            powerMultiplier = 1.16f,
            batters = listOf(
                PlayerProfile("pbks-1", "Prabhsimran Singh", "Keeper Blitz Opener", BattingHand.RHB, 1.14f, 0.006f, 0xC68B59, BeardStyle.FULL),
                PlayerProfile("pbks-2", "Priyansh Arya", "Fearless Leftie", BattingHand.LHB, 1.15f, 0.008f, 0xB97D4B, BeardStyle.STUBBLE),
                PlayerProfile("pbks-3", "Shreyas Iyer", "Captain Tactician", BattingHand.RHB, 1.12f, 0.018f, 0xB87E52, BeardStyle.FULL),
                PlayerProfile("pbks-4", "Marcus Stoinis", "Hulk Power Slogger", BattingHand.RHB, 1.2f, 0.002f, 0xE3B18C, BeardStyle.FULL),
                PlayerProfile("pbks-5", "Glenn Maxwell", "Big Show Reverse-Hit", BattingHand.RHB, 1.22f, -0.002f, 0xE6B58F, BeardStyle.FULL),
                PlayerProfile("pbks-6", "Shashank Singh", "Chase Finisher", BattingHand.RHB, 1.16f, 0.012f, 0xA66E43, BeardStyle.FULL)
            ),
            impactPlayer = PlayerProfile("pbks-imp", "Nehal Wadhera", "Impact Left-Hander", BattingHand.LHB, 1.14f, 0.014f, 0xC48B5C, BeardStyle.STUBBLE),
            bowlers = listOf(
                BowlerProfile("pbks-b1", "Arshdeep Singh", "Left-Arm Swing & Death", 139, listOf(DeliveryKind.FAST_YORKER, DeliveryKind.SEAM_GOOD, DeliveryKind.SLOW_CUTTER, DeliveryKind.BOUNCER), 0xC68B59, BeardStyle.FULL),
                BowlerProfile("pbks-b2", "Lockie Ferguson", "Express 150 km/h Pace", 149, listOf(DeliveryKind.BOUNCER, DeliveryKind.FAST_YORKER, DeliveryKind.SEAM_GOOD, DeliveryKind.SLOW_CUTTER), 0xE5B28C, BeardStyle.STUBBLE),
                BowlerProfile("pbks-b3", "Yuzvendra Chahal", "Flighted Leg-Spin", 87, listOf(DeliveryKind.OFF_SPIN, DeliveryKind.SLOW_CUTTER, DeliveryKind.OFF_SPIN, DeliveryKind.SEAM_GOOD), 0xC48B5C, BeardStyle.STUBBLE)
            )
        ),
        SquadId.LSG to SquadConfig(
            id = SquadId.LSG,
            name = "Lucknow Super Giants",
            shortName = "LSG",
            city = "Lucknow",
            venue = "Ekana Cricket Stadium, Lucknow",
            motto = "Ab Apni Baari Hai",
            specialtyLabel = "+14% Middle-Order Power · Ekana Strikers",
            portraitResId = R.drawable.face_lsg_captain,
            primaryColor = Color(0xFF0284C7),
            secondaryColor = Color(0xFFF97316),
            jerseyColorHex = 0x0284C7,
            accentColorHex = 0xF97316,
            padsColorHex = 0x0C4A6E,
            helmetColorHex = 0x0369A1,
            sweetSpotBonus = 0.008f,
            powerMultiplier = 1.14f,
            batters = listOf(
                PlayerProfile("lsg-1", "Mitchell Marsh", "Bison Power Opener", BattingHand.RHB, 1.18f, 0.006f, 0xE6B58F, BeardStyle.STUBBLE),
                PlayerProfile("lsg-2", "Aiden Markram", "Classical Top-Order", BattingHand.RHB, 1.07f, 0.02f, 0xE3B18C, BeardStyle.STUBBLE),
                PlayerProfile("lsg-3", "Nicholas Pooran", "Nicky P Six Machine", BattingHand.LHB, 1.24f, 0.008f, 0x9F643A, BeardStyle.FULL),
                PlayerProfile("lsg-4", "Rishabh Pant", "Captain Dynamic Keeper", BattingHand.LHB, 1.17f, 0.014f, 0xC68B59, BeardStyle.FULL),
                PlayerProfile("lsg-5", "David Miller", "Killer Miller Finisher", BattingHand.LHB, 1.18f, 0.012f, 0xE5B28C, BeardStyle.STUBBLE),
                PlayerProfile("lsg-6", "Ayush Badoni", "360 Young Finisher", BattingHand.RHB, 1.08f, 0.014f, 0xB97D4B, BeardStyle.STUBBLE)
            ),
            impactPlayer = PlayerProfile("lsg-imp", "Abdul Samad", "Impact Long-Lever Hitter", BattingHand.RHB, 1.18f, 0.006f, 0xC48B5C, BeardStyle.FULL),
            bowlers = listOf(
                BowlerProfile("lsg-b1", "Mayank Yadav", "155 km/h Express Heat", 151, listOf(DeliveryKind.BOUNCER, DeliveryKind.FAST_YORKER, DeliveryKind.SEAM_GOOD, DeliveryKind.BOUNCER), 0xC68B59, BeardStyle.STUBBLE),
                BowlerProfile("lsg-b2", "Avesh Khan", "Heavy Hard-Length Pace", 141, listOf(DeliveryKind.SEAM_GOOD, DeliveryKind.SLOW_CUTTER, DeliveryKind.BOUNCER, DeliveryKind.FAST_YORKER), 0xB97D4B, BeardStyle.FULL),
                BowlerProfile("lsg-b3", "Ravi Bishnoi", "Quick Wrong-Un Spin", 95, listOf(DeliveryKind.OFF_SPIN, DeliveryKind.SLOW_CUTTER, DeliveryKind.OFF_SPIN, DeliveryKind.SEAM_GOOD), 0xC48B5C, BeardStyle.STUBBLE)
            )
        )
    )

    val LIST: List<SquadConfig> = listOf(
        ALL_MAP.getValue(SquadId.MI),
        ALL_MAP.getValue(SquadId.CSK),
        ALL_MAP.getValue(SquadId.RCB),
        ALL_MAP.getValue(SquadId.KKR),
        ALL_MAP.getValue(SquadId.SRH),
        ALL_MAP.getValue(SquadId.RR),
        ALL_MAP.getValue(SquadId.GT),
        ALL_MAP.getValue(SquadId.DC),
        ALL_MAP.getValue(SquadId.PBKS),
        ALL_MAP.getValue(SquadId.LSG)
    )

    fun get(id: SquadId): SquadConfig = ALL_MAP.getValue(id)

    fun getOpponentSquad(selectedId: SquadId): SquadConfig {
        val rivalId = when (selectedId) {
            SquadId.MI -> SquadId.CSK
            SquadId.CSK -> SquadId.MI
            SquadId.RCB -> SquadId.KKR
            SquadId.KKR -> SquadId.RCB
            SquadId.SRH -> SquadId.RCB
            SquadId.RR -> SquadId.GT
            SquadId.GT -> SquadId.MI
            SquadId.DC -> SquadId.PBKS
            SquadId.PBKS -> SquadId.DC
            SquadId.LSG -> SquadId.CSK
        }
        return ALL_MAP.getValue(rivalId)
    }
}
