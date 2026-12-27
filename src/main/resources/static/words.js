const words = {
  title: ["Family Game Night", "ليلة ألعاب العائلة"],
  hostTitle: ["Host a game night", "ابدأ ليلة ألعاب"],
  intro: [
    "Gather around one laptop. Everyone writes and votes on their own phone.",
    "اجتمعوا حول جهاز واحد. يكتب كل لاعب إجابته ويصوّت من هاتفه.",
  ],
  choosePrompt: ["Round prompt", "سؤال الجولة"],
  settings: ["Set up your game", "إعداد اللعبة"],
  roomName: ["Room name (optional)", "اسم الغرفة (اختياري)"],
  pack: ["Prompt pack", "مجموعة الأسئلة"],
  everyday: ["Everyday chaos", "مواقف يومية"],
  trips: ["Family trips", "رحلات عائلية"],
  imagine: ["Imagine if…", "تخيّل لو…"],
  rounds: ["Number of rounds", "عدد الجولات"],
  create: ["Create room", "إنشاء غرفة"],
  room: ["Room", "الغرفة"],
  joinTitle: ["Join the game", "انضم إلى اللعبة"],
  join: ["Join room", "انضم للغرفة"],
  nick: ["Your nickname", "اسمك في اللعبة"],
  code: ["Room code", "رمز الغرفة"],
  lookup: ["Find room", "ابحث عن الغرفة"],
  sameWifi: [
    "Connect your phone to the same Wi-Fi as the host laptop.",
    "صِل هاتفك بنفس شبكة واي فاي التي يتصل بها جهاز المضيف.",
  ],
  invite: ["Invite players", "دعوة اللاعبين"],
  scan: [
    "Scan with a phone camera or open this address on the same Wi-Fi.",
    "امسح الرمز بكاميرا الهاتف أو افتح هذا العنوان على نفس شبكة واي فاي.",
  ],
  address: ["Laptop network address", "عنوان جهاز المضيف"],
  noAddress: [
    "Connect the laptop to Wi-Fi to get a join address.",
    "صِل الجهاز بالواي فاي للحصول على رابط الانضمام.",
  ],
  players: ["Players", "اللاعبون"],
  empty: ["Waiting for the first player…", "بانتظار أول لاعب…"],
  lobby: ["Lobby", "غرفة الانتظار"],
  waiting: ["The host will start the round.", "سيبدأ المضيف الجولة."],
  twoPlayers: [
    "At least two players are needed to start.",
    "يلزم لاعبان على الأقل لبدء الجولة.",
  ],
  custom: ["Custom prompt (optional)", "سؤال من اختيارك (اختياري)"],
  start: ["Start round", "ابدأ الجولة"],
  round: ["Round", "الجولة"],
  writing: ["Write an answer", "اكتب إجابة"],
  voting: ["Vote for a favorite", "صوّت لإجابتك المفضلة"],
  reveal: ["Round results", "نتائج الجولة"],
  answer: ["Your answer", "إجابتك"],
  submit: ["Submit answer", "أرسل الإجابة"],
  saved: [
    "Answer is in. Waiting for voting to open.",
    "تم إرسال إجابتك. انتظر بدء التصويت.",
  ],
  answers: ["Answers in", "الإجابات المستلمة"],
  votes: ["Votes in", "الأصوات المستلمة"],
  openVote: ["Open voting", "افتح التصويت"],
  twoAnswers: [
    "At least two answers are needed to vote.",
    "يلزم تقديم إجابتين على الأقل للتصويت.",
  ],
  oneVote: ["Wait for at least one vote.", "انتظر صوتاً واحداً على الأقل."],
  closeVote: ["Reveal results", "اعرض النتائج"],
  own: ["Yours", "إجابتك"],
  selected: ["Your pick", "اختيارك"],
  voteHint: [
    "Pick one answer. You can change your vote until the reveal.",
    "اختر إجابة واحدة. يمكنك تغيير صوتك حتى عرض النتائج.",
  ],
  next: ["Next round", "الجولة التالية"],
  finish: ["Finish game", "إنهاء اللعبة"],
  finished: ["Final scoreboard", "النتائج النهائية"],
  pts: ["pts", "نقاط"],
  rematch: ["Play again", "العب مجدداً"],
  recap: ["Save recap", "احفظ الملخص"],
  history: ["Round highlights", "أبرز إجابات الجولات"],
  end: ["Discard game", "احذف اللعبة"],
  confirmEnd: [
    "Discard this game and its saved progress?",
    "هل تريد حذف هذه اللعبة وتقدمها المحفوظ؟",
  ],
  nameTaken: [
    "That nickname is taken. Try another.",
    "هذا الاسم مستخدم. جرّب اسماً آخر.",
  ],
  roomGone: [
    "This room has closed or the code is incorrect.",
    "أُغلقت الغرفة أو الرمز غير صحيح.",
  ],
  started: [
    "This game has started. Join the next game.",
    "بدأت هذه اللعبة. انضم إلى اللعبة التالية.",
  ],
  stale: [
    "The round has changed. Check the current screen.",
    "تغيّرت الجولة. تحقّق من الشاشة الحالية.",
  ],
  rejoin: ["Join the room again.", "انضم إلى الغرفة من جديد."],
  invalidText: ["Check the length of your entry.", "تحقق من طول النص."],
  unknown: [
    "Could not complete that action. Try again.",
    "تعذّر إكمال الطلب. حاول مجدداً.",
  ],
  network: [
    "Connection interrupted. Reconnecting…",
    "انقطع الاتصال. جارٍ إعادة الاتصال…",
  ],
  activeRoom: ["A room is already open.", "توجد غرفة مفتوحة بالفعل."],
  again: ["Find another room", "البحث عن غرفة أخرى"],
  tied: ["Joint winners", "فائزون بالتعادل"],
  winner: ["Winner", "الفائز"],
  locked: ["Waiting for the host to continue.", "بانتظار متابعة المضيف."],
  changeNet: [
    "Choose the laptop’s Wi-Fi address if several are listed.",
    "إذا ظهرت عدة عناوين فاختر عنوان واي فاي للجهاز.",
  ],
};
const prompts = {
  everyday: [
    [
      "Dinner was going perfectly until someone brought out ___.",
      "كان العشاء يسير على ما يرام حتى أخرج أحدهم ___.",
    ],
    [
      "The missing TV remote turned up inside ___.",
      "وجدنا جهاز تحكم التلفاز المفقود داخل ___.",
    ],
    [
      "Our kitchen needs a sign that says “___.”",
      "يحتاج مطبخنا إلى لافتة تقول «___».",
    ],
    [
      "The best excuse for being late to breakfast is ___.",
      "أفضل عذر للتأخر عن الإفطار هو ___.",
    ],
    [
      "The doorbell rang. On the doorstep was ___.",
      "رنّ جرس الباب. وجدنا أمامه ___.",
    ],
  ],
  trips: [
    [
      "Five minutes into the road trip, we realized we forgot ___.",
      "بعد خمس دقائق من بدء الرحلة اكتشفنا أننا نسينا ___.",
    ],
    ["Our suitcase was full of ___.", "كانت حقيبتنا مليئة بـ ___."],
    ["The map said turn left at ___.", "قالت الخريطة أن ننعطف يساراً عند ___."],
    ["The most surprising souvenir was ___.", "أغرب تذكار حصلنا عليه كان ___."],
    [
      "Our picnic would have been perfect if we had packed ___.",
      "كانت نزهتنا لتكون مثالية لو أحضرنا ___.",
    ],
  ],
  imagine: [
    [
      "If our couch could talk, its first words would be “___.”",
      "لو تحدثت أريكتنا لكانت أولى كلماتها «___».",
    ],
    [
      "My very specific superpower would be ___.",
      "قوتي الخارقة الغريبة ستكون ___.",
    ],
    [
      "If pets ran a restaurant, the special would be ___.",
      "لو أدارت الحيوانات مطعماً لكان طبقه المميز ___.",
    ],
    [
      "We invented a holiday just to celebrate ___.",
      "ابتكرنا عطلة فقط لنحتفل بـ ___.",
    ],
    [
      "Our spaceship has one house rule: ___.",
      "في مركبتنا الفضائية قاعدة واحدة: ___.",
    ],
  ],
};
