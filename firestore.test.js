const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

function sampleGarment(uid, overrides = {}) {
  const now = new Date(Date.now() - 3000);
  return {
    userId: uid,
    name: "Chanderi Kurta",
    category: "Ethnic",
    color: "Heritage Green",
    colorHex: 0xFF233D32,
    fabric: "Silk Cotton",
    occasions: ["Festive", "Wedding"],
    seasons: ["All-Season"],
    priceInr: 4200,
    favorite: true,
    inLaundry: false,
    archived: false,
    wearCount: 3,
    aiConfidence: 0.92,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function sampleOutfit(uid, overrides = {}) {
  const now = new Date(Date.now() - 3000);
  return {
    userId: uid,
    title: "Monsoon Studio Edit",
    occasion: "Work",
    garmentIds: ["g_1", "g_2"],
    explanation: "Breathable khadi keeps you sharp in humidity.",
    favorite: true,
    wearCount: 1,
    source: "AI_SAATHI",
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function samplePlannerEntry(uid, overrides = {}) {
  const now = new Date(Date.now() - 3000);
  return {
    userId: uid,
    dateKey: "2026-12-16",
    occasion: "Client Pitch",
    outfitId: "outfit_1",
    outfitTitle: "Monsoon Studio Edit",
    garmentIds: ["g_1", "g_2"],
    worn: false,
    tripName: "Jaipur Offsite",
    destinationCity: "Jaipur",
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function sampleWishlistEntry(uid, overrides = {}) {
  const now = new Date(Date.now() - 3000);
  return {
    userId: uid,
    productId: "prod_01",
    productName: "Comet Aeon Suede Sneaker",
    brand: "Comet",
    variantLabel: "UK 9 / Ivory",
    targetPriceInr: 4200,
    currentBestPriceInr: 4499,
    alertEnabled: true,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function sampleFeedback(uid, overrides = {}) {
  const now = new Date(Date.now() - 3000);
  return {
    userId: uid,
    outfitSignature: "g_1+g_2",
    action: "SAVED",
    occasion: "Work",
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

test("Unauthenticated user cannot read, list, or write any collection or unknown root path", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();

  await assertFails(unauthDb.collection("users").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("unknown_root").doc("doc_1").get());
  await assertFails(unauthDb.collection("unknown_root").doc("doc_1").set({ hello: "world" }));

  for (const sub of ["garments", "outfits", "planner", "wishlist", "feedback"]) {
    await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection(sub).where("userId", "==", ALICE_UID).get());
    await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection(sub).doc("item_1").get());
  }

  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("garments").doc("g_1").set(sampleGarment(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("planner").doc("p_1").set(samplePlannerEntry(ALICE_UID))
  );
});

test("Authenticated owner can create, read, and partially update their profile, while root /users listing is blocked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Root /users listing is explicitly denied to prevent user enumeration
  await assertFails(aliceDb.collection("users").get());
  await assertFails(aliceDb.collection("users").where("userId", "==", ALICE_UID).get());

  // Owner get on non-existent and existing profile succeeds
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      preferredName: "Aarav",
      presentationPreference: "Gender-Inclusive",
      aesthetics: ["Minimalist", "Indo-Western"],
      categories: ["Ethnic", "Outerwear"],
      climateCity: "Bengaluru",
      onboardingCompleted: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      preferredName: "Aarav K.",
      climateCity: "Mumbai",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field / shadow update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt tamper or userId tamper
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      userId: BOB_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("UID-scoped queries succeed on empty and populated wardrobe/planner collections, while unfiltered or spoofed queries fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const aliceRef = aliceDb.collection("users").doc(ALICE_UID);

  // Empty collection UID-scoped queries matching Kotlin WardrobeDataSource & firestore.indexes.json succeed
  await assertSucceeds(aliceRef.collection("garments").where("userId", "==", ALICE_UID).orderBy("updatedAt", "desc").get());
  await assertSucceeds(aliceRef.collection("outfits").where("userId", "==", ALICE_UID).orderBy("updatedAt", "desc").get());
  await assertSucceeds(aliceRef.collection("planner").where("userId", "==", ALICE_UID).orderBy("dateKey", "asc").get());
  await assertSucceeds(aliceRef.collection("wishlist").where("userId", "==", ALICE_UID).orderBy("updatedAt", "desc").get());
  await assertSucceeds(aliceRef.collection("feedback").where("userId", "==", ALICE_UID).orderBy("createdAt", "desc").get());

  // Unfiltered or wrong-UID subcollection queries MUST be rejected at the rule layer
  await assertFails(aliceRef.collection("garments").get());
  await assertFails(aliceRef.collection("outfits").get());
  await assertFails(aliceRef.collection("planner").get());
  await assertFails(aliceRef.collection("wishlist").get());
  await assertFails(aliceRef.collection("feedback").get());
  await assertFails(aliceRef.collection("garments").where("userId", "==", BOB_UID).get());
  await assertFails(aliceRef.collection("planner").where("userId", "==", BOB_UID).get());

  // Seed populated data and verify filtered composite-index queries
  await assertSucceeds(aliceRef.collection("garments").doc("g_1").set(sampleGarment(ALICE_UID, { imageUri: "https://cdn.example.com/1.jpg" })));
  await assertSucceeds(aliceRef.collection("outfits").doc("o_1").set(sampleOutfit(ALICE_UID)));
  await assertSucceeds(aliceRef.collection("planner").doc("p_1").set(samplePlannerEntry(ALICE_UID)));
  await assertSucceeds(aliceRef.collection("wishlist").doc("w_1").set(sampleWishlistEntry(ALICE_UID)));
  await assertSucceeds(aliceRef.collection("feedback").doc("f_1").set(sampleFeedback(ALICE_UID)));

  await assertSucceeds(
    aliceRef.collection("garments")
      .where("userId", "==", ALICE_UID)
      .where("archived", "==", false)
      .orderBy("updatedAt", "desc")
      .get()
  );
  await assertSucceeds(
    aliceRef.collection("garments")
      .where("userId", "==", ALICE_UID)
      .where("imageUri", "==", "https://cdn.example.com/1.jpg")
      .limit(1)
      .get()
  );
  await assertSucceeds(
    aliceRef.collection("planner")
      .where("userId", "==", ALICE_UID)
      .where("worn", "==", false)
      .orderBy("dateKey", "asc")
      .get()
  );
});

test("Complete cross-user isolation blocks Bob across users, garments, outfits, planner, wishlist, and feedback", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      preferredName: "Aarav",
      onboardingCompleted: true,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("garments").doc("garment_1").set(sampleGarment(ALICE_UID)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("outfits").doc("outfit_1").set(sampleOutfit(ALICE_UID)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("planner").doc("plan_1").set(samplePlannerEntry(ALICE_UID)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("wishlist").doc("wish_1").set(sampleWishlistEntry(ALICE_UID)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("feedback").doc("fb_1").set(sampleFeedback(ALICE_UID)));

  // Bob cannot get or update or delete Alice's root profile
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).set({
    userId: BOB_UID,
    preferredName: "Bob",
    onboardingCompleted: true,
    createdAt: created,
    updatedAt: created,
  }));
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ preferredName: "Hacked", updatedAt: new Date(Date.now() - 1000) }));
  await assertFails(bobDb.collection("users").doc(ALICE_UID).delete());

  const targets = [
    ["garments", "garment_1", sampleGarment(BOB_UID), { name: "Stolen" }],
    ["outfits", "outfit_1", sampleOutfit(BOB_UID), { title: "Stolen" }],
    ["planner", "plan_1", samplePlannerEntry(BOB_UID), { outfitTitle: "Stolen" }],
    ["wishlist", "wish_1", sampleWishlistEntry(BOB_UID), { targetPriceInr: 1 }],
    ["feedback", "fb_1", sampleFeedback(BOB_UID), { action: "REJECTED" }],
  ];

  for (const [sub, docId, bobPayload, updatePatch] of targets) {
    const aliceSub = bobDb.collection("users").doc(ALICE_UID).collection(sub);
    // Cross-user list (both unfiltered and UID-filtered) & get
    await assertFails(aliceSub.get());
    await assertFails(aliceSub.where("userId", "==", ALICE_UID).get());
    await assertFails(aliceSub.where("userId", "==", BOB_UID).get());
    await assertFails(aliceSub.doc(docId).get());
    // Cross-user create, update, delete
    await assertFails(aliceSub.doc("injected_1").set(bobPayload));
    await assertFails(aliceSub.doc(docId).update({ ...updatePatch, updatedAt: new Date(Date.now() - 1000) }));
    await assertFails(aliceSub.doc(docId).delete());

    // Identity spoofing: Alice writing Bob's UID in document body under Alice's path must fail
    await assertFails(
      aliceDb.collection("users").doc(ALICE_UID).collection(sub).doc("spoof_1").set(bobPayload)
    );
  }
});

test("Validation rejects id field, future timestamps, empty required strings, out-of-range metrics, invalid enums, and feedback updates", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 3000);

  // Reject @DocumentId `id` field inside document body
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("garments").doc("g_bad").set(
      sampleGarment(ALICE_UID, { id: "g_bad", createdAt: now, updatedAt: now })
    )
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("garments").doc("g_future").set(
      sampleGarment(ALICE_UID, { createdAt: new Date(Date.now() + 60000), updatedAt: now })
    )
  );

  // Reject blank garment category
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("garments").doc("g_empty_cat").set(
      sampleGarment(ALICE_UID, { category: "", createdAt: now, updatedAt: now })
    )
  );

  // Reject negative garment wearCount or oversized priceInr
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("garments").doc("g_neg_wear").set(
      sampleGarment(ALICE_UID, { priceInr: 10000001, wearCount: -1, createdAt: now, updatedAt: now })
    )
  );

  // Reject invalid outfit source enum and empty garmentIds list
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("outfits").doc("o_bad_src").set(
      sampleOutfit(ALICE_UID, { garmentIds: [], source: "UNKNOWN_ENGINE", createdAt: now, updatedAt: now })
    )
  );

  // Reject planner entry missing dateKey or with immutable userId tamper on update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("planner").doc("p_bad").set(
      samplePlannerEntry(ALICE_UID, { dateKey: "", createdAt: now, updatedAt: now })
    )
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("planner").doc("p_ok").set(
      samplePlannerEntry(ALICE_UID, { createdAt: now, updatedAt: now })
    )
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("planner").doc("p_ok").update({
      userId: BOB_UID,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Seed valid wishlist doc, then verify update rejects negative targetPriceInr
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("wishlist").doc("wish_prod_01").set(
      sampleWishlistEntry(ALICE_UID, { createdAt: now, updatedAt: now })
    )
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("wishlist").doc("wish_prod_01").update({
      targetPriceInr: -50,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject invalid feedback action & updates on immutable feedback records
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("feedback").doc("fb_bad").set(
      sampleFeedback(ALICE_UID, { action: "HACKED", createdAt: now, updatedAt: now })
    )
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("feedback").doc("fb_ok").set(
      sampleFeedback(ALICE_UID, { action: "WORN", createdAt: now, updatedAt: now })
    )
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("feedback").doc("fb_ok").update({
      action: "REJECTED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject invalid user document ID characters on list
  const slashDb = testEnv.authenticatedContext("bad/uid").firestore();
  await assertFails(slashDb.collection("users").doc("bad").collection("garments").where("userId", "==", "bad/uid").get());
});

test("Hardened rules reject anonymous providers, unverified emails, unsafe imageUri schemes, oversized list items, and wearCount rollback", async () => {
  const now = new Date(Date.now() - 3000);

  // Anonymous provider must be denied even when UID matches path
  const anonDb = testEnv.authenticatedContext("anon_user_1", {
    firebase: { sign_in_provider: "anonymous" },
  }).firestore();
  await assertFails(
    anonDb.collection("users").doc("anon_user_1").set({
      userId: "anon_user_1",
      preferredName: "Anon",
      onboardingCompleted: true,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    anonDb.collection("users").doc("anon_user_1").collection("garments").doc("g_1").set(sampleGarment("anon_user_1"))
  );

  // Unverified email token must be denied
  const unverifiedDb = testEnv.authenticatedContext("unverified_1", {
    email: "unverified@example.com",
    email_verified: false,
    firebase: { sign_in_provider: "password" },
  }).firestore();
  await assertFails(
    unverifiedDb.collection("users").doc("unverified_1").collection("garments").doc("g_1").set(sampleGarment("unverified_1"))
  );

  // Verified Google user succeeds and enforces imageUri + wearCount monotonicity
  const googleDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
    firebase: { sign_in_provider: "google.com" },
  }).firestore();
  const garmentsRef = googleDb.collection("users").doc(ALICE_UID).collection("garments");
  const outfitsRef = googleDb.collection("users").doc(ALICE_UID).collection("outfits");

  await assertFails(garmentsRef.doc("g_js").set(sampleGarment(ALICE_UID, { imageUri: "javascript:alert(1)" })));
  await assertFails(garmentsRef.doc("g_http").set(sampleGarment(ALICE_UID, { imageUri: "http://insecure.example.com/1.jpg" })));
  await assertFails(garmentsRef.doc("g_etc").set(sampleGarment(ALICE_UID, { imageUri: "file:///etc/passwd" })));
  await assertFails(garmentsRef.doc("g_ws").set(sampleGarment(ALICE_UID, { imageUri: "https://cdn.example.com/bad path.jpg" })));
  await assertFails(garmentsRef.doc("g_longlist").set(sampleGarment(ALICE_UID, { occasions: ["x".repeat(81)] })));

  // Valid internal app path & HTTPS imageUri succeed
  await assertSucceeds(
    garmentsRef.doc("g_valid_1").set(
      sampleGarment(ALICE_UID, {
        wearCount: 4,
        imageUri: "file:///data/user/0/com.aistudio.stylesaathi.kxmzpq/files/wardrobe/g_1.jpg",
      })
    )
  );
  await assertSucceeds(outfitsRef.doc("o_valid_1").set(sampleOutfit(ALICE_UID, { wearCount: 3 })));

  // Reject wearCount rollback tampering on garment and outfit updates
  await assertFails(
    garmentsRef.doc("g_valid_1").update({
      wearCount: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    outfitsRef.doc("o_valid_1").update({
      wearCount: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Monotonic wearCount increment succeeds
  await assertSucceeds(
    garmentsRef.doc("g_valid_1").update({
      wearCount: 5,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Owner-only wardrobe & planner rules reject whitespace-only values, malformed reference IDs, immutable field edits, and allow owner delete", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const aliceRef = aliceDb.collection("users").doc(ALICE_UID);
  const now = new Date(Date.now() - 3000);

  // Reject whitespace-only required fields
  await assertFails(
    aliceRef.set({
      userId: ALICE_UID,
      preferredName: "   ",
      onboardingCompleted: true,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(aliceRef.collection("garments").doc("g_ws_name").set(sampleGarment(ALICE_UID, { name: "   " })));
  await assertFails(aliceRef.collection("planner").doc("p_ws_title").set(samplePlannerEntry(ALICE_UID, { outfitTitle: "   " })));
  await assertFails(aliceRef.collection("planner").doc("p_ws_date").set(samplePlannerEntry(ALICE_UID, { dateKey: "   " })));

  // Reject malformed garmentIds / outfitId path-traversal strings
  await assertFails(
    aliceRef.collection("outfits").doc("o_bad_gid").set(sampleOutfit(ALICE_UID, { garmentIds: ["g_1", "../secret"] }))
  );
  await assertFails(
    aliceRef.collection("planner").doc("p_bad_oid").set(samplePlannerEntry(ALICE_UID, { outfitId: "bad/outfit/id" }))
  );
  await assertFails(
    aliceRef.collection("planner").doc("p_bad_gid").set(samplePlannerEntry(ALICE_UID, { garmentIds: ["g_1", "g_2", "bad/id"] }))
  );

  // Reject oversized list elements at index 2+
  await assertFails(
    aliceRef.collection("garments").doc("g_longlist_idx2").set(
      sampleGarment(ALICE_UID, { occasions: ["Festive", "Wedding", "z".repeat(81)] })
    )
  );

  // Create valid wardrobe & planner docs, verify immutable fields and owner delete
  await assertSucceeds(aliceRef.collection("garments").doc("g_del_1").set(sampleGarment(ALICE_UID)));
  await assertSucceeds(aliceRef.collection("outfits").doc("o_del_1").set(sampleOutfit(ALICE_UID)));
  await assertSucceeds(aliceRef.collection("planner").doc("p_del_1").set(samplePlannerEntry(ALICE_UID, { outfitId: "" })));

  // Immutable `source` on outfits and `createdAt` on planner cannot be changed
  await assertFails(
    aliceRef.collection("outfits").doc("o_del_1").update({
      source: "STYLE_STUDIO",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceRef.collection("planner").doc("p_del_1").update({
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Owner can update outfit & planner & wishlist fields and delete their own wardrobe/planner/wishlist/feedback docs
  await assertSucceeds(
    aliceRef.collection("outfits").doc("o_del_1").update({
      title: "Monsoon Studio Edit v2",
      favorite: false,
      wearCount: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    aliceRef.collection("planner").doc("p_del_1").update({
      worn: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(aliceRef.collection("wishlist").doc("w_del_1").set(sampleWishlistEntry(ALICE_UID)));
  await assertSucceeds(
    aliceRef.collection("wishlist").doc("w_del_1").update({
      alertEnabled: false,
      targetPriceInr: 3800,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(aliceRef.collection("feedback").doc("f_del_1").set(sampleFeedback(ALICE_UID)));

  await assertSucceeds(aliceRef.collection("garments").doc("g_del_1").delete());
  await assertSucceeds(aliceRef.collection("outfits").doc("o_del_1").delete());
  await assertSucceeds(aliceRef.collection("planner").doc("p_del_1").delete());
  await assertSucceeds(aliceRef.collection("wishlist").doc("w_del_1").delete());
  await assertSucceeds(aliceRef.collection("feedback").doc("f_del_1").delete());
});

test("Rules reject anonymous provider_id, missing email_verified claim, and invalid garment/planner schemas", async () => {
  const now = new Date(Date.now() - 3000);

  // Anonymous provider_id claim must be denied
  const anonProviderDb = testEnv.authenticatedContext("anon_pid_1", {
    provider_id: "anonymous",
  }).firestore();
  await assertFails(
    anonProviderDb.collection("users").doc("anon_pid_1").collection("garments").doc("g_1").set(sampleGarment("anon_pid_1"))
  );

  // Token containing email without email_verified == true must be denied
  const missingVerifiedFlagDb = testEnv.authenticatedContext("unverified_2", {
    email: "noflag@example.com",
    firebase: { sign_in_provider: "password" },
  }).firestore();
  await assertFails(
    missingVerifiedFlagDb.collection("users").doc("unverified_2").collection("planner").doc("p_1").set(samplePlannerEntry("unverified_2"))
  );

  // Invalid schemas on garments, outfits, and planner must be denied
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
    firebase: { sign_in_provider: "google.com" },
  }).firestore();
  const aliceRef = aliceDb.collection("users").doc(ALICE_UID);

  // Missing required field (`category`)
  const missingCatGarment = sampleGarment(ALICE_UID, { createdAt: now, updatedAt: now });
  delete missingCatGarment.category;
  await assertFails(aliceRef.collection("garments").doc("g_missing_cat").set(missingCatGarment));

  // Extra unwhitelisted field (`role`)
  await assertFails(
    aliceRef.collection("garments").doc("g_extra_field").set(
      sampleGarment(ALICE_UID, { role: "admin", createdAt: now, updatedAt: now })
    )
  );

  // Wrong field type (float for integer `priceInr` / string for int `wearCount`)
  await assertFails(
    aliceRef.collection("garments").doc("g_bad_type").set(
      sampleGarment(ALICE_UID, { priceInr: 1299.5, createdAt: now, updatedAt: now })
    )
  );
  await assertFails(
    aliceRef.collection("planner").doc("p_bad_type").set(
      samplePlannerEntry(ALICE_UID, { worn: "yes", createdAt: now, updatedAt: now })
    )
  );

  // Missing required field (`outfitTitle`) on planner
  const missingTitlePlanner = samplePlannerEntry(ALICE_UID, { createdAt: now, updatedAt: now });
  delete missingTitlePlanner.outfitTitle;
  await assertFails(aliceRef.collection("planner").doc("p_missing_title").set(missingTitlePlanner));

  // Reject oversized list elements & malformed garmentIds at index 6+
  await assertFails(
    aliceRef.collection("garments").doc("g_longlist_idx7").set(
      sampleGarment(ALICE_UID, {
        occasions: ["Puja", "Wedding", "Sangeet", "Haldi", "Reception", "Dinner", "Work", "x".repeat(81)],
        createdAt: now,
        updatedAt: now,
      })
    )
  );
  await assertFails(
    aliceRef.collection("outfits").doc("o_bad_gid_idx6").set(
      sampleOutfit(ALICE_UID, {
        garmentIds: ["g_1", "g_2", "g_3", "g_4", "g_5", "g_6", "../escape"],
        createdAt: now,
        updatedAt: now,
      })
    )
  );
});
