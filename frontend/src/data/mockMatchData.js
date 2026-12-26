export const INITIAL_MOCK_MATCH = {
  publicId: 'demo',
  internalMatchId: 101,
  teamA: 'India',
  teamB: 'Australia',
  status: 'LIVE',
  inningsNumber: 2,
  battingTeam: 'India',
  bowlingTeam: 'Australia',
  runs: 142,
  wickets: 3,
  oversDisplay: '15.2',
  crr: '9.26',
  target: 184,
  rrr: '9.00',
  runsNeeded: 42,
  ballsRemaining: 28,
  currentOverNumber: 16,
  predictionOpenOver: 17,
  simulatorStatus: 'RUNNING',
  tickIntervalMs: 2500,
  batters: [
    { name: 'V. Kohli', runs: 64, balls: 41, fours: 6, sixes: 2, sr: '156.1', onStrike: true },
    { name: 'H. Pandya', runs: 22, balls: 11, fours: 2, sixes: 1, sr: '200.0', onStrike: false },
  ],
  bowler: { name: 'M. Starc', overs: '3.2', maidens: 0, runs: 31, wickets: 1, econ: '9.30' },
};

export const MOCK_SCORECARD = {
  innings1: {
    title: 'Australia — 183/6 (20.0 ov)',
    batters: [
      { name: 'T. Head', status: 'c Bumrah b Arshdeep', runs: 48, balls: 29, fours: 6, sixes: 2, sr: '165.5' },
      { name: 'M. Marsh', status: 'b Kuldeep', runs: 34, balls: 24, fours: 3, sixes: 2, sr: '141.7' },
      { name: 'G. Maxwell', status: 'c Kohli b Bumrah', runs: 51, balls: 26, fours: 4, sixes: 4, sr: '196.2' },
      { name: 'M. Stoinis', status: 'not out', runs: 28, balls: 19, fours: 2, sixes: 1, sr: '147.4' },
    ],
    bowlers: [
      { name: 'J. Bumrah', overs: '4.0', maidens: 0, runs: 24, wickets: 2, econ: '6.00' },
      { name: 'A. Singh', overs: '4.0', maidens: 0, runs: 38, wickets: 2, econ: '9.50' },
      { name: 'K. Yadav', overs: '4.0', maidens: 0, runs: 33, wickets: 1, econ: '8.25' },
    ],
  },
  innings2: {
    title: 'India — 142/3 (15.2 ov)',
    batters: [
      { name: 'R. Sharma', status: 'c Inglis b Hazlewood', runs: 31, balls: 19, fours: 4, sixes: 2, sr: '163.2' },
      { name: 'Y. Jaiswal', status: 'b Starc', runs: 18, balls: 14, fours: 3, sixes: 0, sr: '128.6' },
      { name: 'V. Kohli', status: 'not out', runs: 64, balls: 41, fours: 6, sixes: 2, sr: '156.1' },
      { name: 'S. Yadav', status: 'c Maxwell b Zampa', runs: 5, balls: 7, fours: 0, sixes: 0, sr: '71.4' },
      { name: 'H. Pandya', status: 'not out', runs: 22, balls: 11, fours: 2, sixes: 1, sr: '200.0' },
    ],
    bowlers: [
      { name: 'M. Starc', overs: '3.2', maidens: 0, runs: 31, wickets: 1, econ: '9.30' },
      { name: 'J. Hazlewood', overs: '3.0', maidens: 0, runs: 26, wickets: 1, econ: '8.67' },
      { name: 'A. Zampa', overs: '4.0', maidens: 0, runs: 35, wickets: 1, econ: '8.75' },
      { name: 'P. Cummins', overs: '3.0', maidens: 0, runs: 29, wickets: 0, econ: '9.67' },
    ],
  },
};

export const MOCK_BALLS = [
  {
    sequenceNumber: 194,
    overNumber: 16,
    ballInOver: 2,
    outcome: 'SIX',
    runsOffBat: 6,
    extraRuns: 0,
    batterName: 'V. Kohli',
    bowlerName: 'M. Starc',
    commentaryText: '15.2 M. Starc to V. Kohli, SIX! 6 runs added to the total.',
    commentarySource: 'AI',
  },
  {
    sequenceNumber: 193,
    overNumber: 16,
    ballInOver: 1,
    outcome: 'ONE',
    runsOffBat: 1,
    extraRuns: 0,
    batterName: 'H. Pandya',
    bowlerName: 'M. Starc',
    commentaryText: '15.1 M. Starc to H. Pandya, 1 run.',
    commentarySource: 'TEMPLATE',
  },
  {
    sequenceNumber: 192,
    overNumber: 15,
    ballInOver: 6,
    outcome: 'FOUR',
    runsOffBat: 4,
    extraRuns: 0,
    batterName: 'V. Kohli',
    bowlerName: 'A. Zampa',
    commentaryText: '14.6 A. Zampa to V. Kohli, FOUR! Boundary scored.',
    commentarySource: 'AI',
  },
  {
    sequenceNumber: 191,
    overNumber: 15,
    ballInOver: 5,
    outcome: 'WICKET',
    runsOffBat: 0,
    extraRuns: 0,
    batterName: 'S. Yadav',
    bowlerName: 'A. Zampa',
    commentaryText: '14.5 A. Zampa to S. Yadav, OUT! Wicket falls.',
    commentarySource: 'AI',
  },
];

export const MOCK_LEADERBOARD = [
  { rank: 1, username: 'cricket_oracle', totalPoints: 84, exactHits: 6 },
  { rank: 2, username: 'fan_rohit', totalPoints: 68, exactHits: 5 },
  { rank: 3, username: 'starc_yorker', totalPoints: 57, exactHits: 4 },
  { rank: 4, username: 'admin_krikbuzz', totalPoints: 42, exactHits: 3 },
];

export const MOCK_CHAT = [
  { id: 1, username: 'cricket_oracle', content: 'Kohli pacing this chase brilliantly!', createdAt: '22:18:10' },
  { id: 2, username: 'starc_yorker', content: 'Over 16 is huge, going for bucket C (11+)', createdAt: '22:19:02' },
];

export const MOCK_PREDICTION_HISTORY = [
  { id: 1, match: 'IND vs AUS', innings: 2, overNumber: 15, predicted: 'B', actualBucket: 'B', actualRuns: 9, points: 10, status: 'SETTLED' },
  { id: 2, match: 'IND vs AUS', innings: 2, overNumber: 14, predicted: 'C', actualBucket: 'B', actualRuns: 7, points: 3, status: 'SETTLED' },
  { id: 3, match: 'IND vs AUS', innings: 2, overNumber: 16, predicted: 'B', actualBucket: null, actualRuns: null, points: 0, status: 'PENDING' },
];
