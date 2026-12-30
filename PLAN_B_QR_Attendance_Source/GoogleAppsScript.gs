// PLAN B QR Attendance backend. Deploy as Web App (Execute as: Me; Access: Anyone).
const SPREADSHEET_ID = "AKfycby9JvSRNUWK9Y9mxj-s95pcdNyGzK2R2VybD4pc3rC1-mAqzvgH-50-EFmYG4iVXUbpyw";

function doPost(e) {
  try {
    const data = JSON.parse(e.postData.contents || "{}");
    const ss = SpreadsheetApp.openById(SPREADSHEET_ID);
    const members = getOrCreateSheet_(ss, "Members", ["Member ID", "Full Name", "Organization", "Registered At"]);
    const attendance = getOrCreateSheet_(ss, "Attendance", ["Member ID", "Full Name", "Organization", "Date", "Time", "Timestamp"]);
    if (data.action === "register") {
      if (!data.memberId || !data.name) throw new Error("Kulang ang member details.");
      const rows = members.getDataRange().getValues();
      if (rows.slice(1).some(r => String(r[0]) === String(data.memberId))) throw new Error("Existing member ID.");
      members.appendRow([data.memberId, data.name, "PLAN B", new Date()]);
      return json_({success:true, message:"Member registered."});
    }
    if (data.action === "attendance") {
      const rows = members.getDataRange().getValues();
      const member = rows.slice(1).find(r => String(r[0]) === String(data.memberId));
      if (!member) throw new Error("Hindi rehistradong PLAN B member.");
      const lock = LockService.getScriptLock(); lock.waitLock(10000);
      try {
        const existing = attendance.getDataRange().getValues();
        const today = Utilities.formatDate(new Date(), Session.getScriptTimeZone(), "yyyy-MM-dd");
        if (existing.slice(1).some(r => String(r[0]) === String(data.memberId) && String(r[3]) === today))
          throw new Error("Na-record na ang attendance ng member ngayong araw.");
        const stamp = new Date();
        const date = Utilities.formatDate(stamp, Session.getScriptTimeZone(), "yyyy-MM-dd");
        const time = Utilities.formatDate(stamp, Session.getScriptTimeZone(), "hh:mm:ss a");
        attendance.appendRow([data.memberId, member[1], "PLAN B", date, time, stamp]);
      } finally { lock.releaseLock(); }
      return json_({success:true, message:"Attendance saved."});
    }
    throw new Error("Unknown action.");
  } catch (err) { return json_({success:false, message:String(err.message || err)}); }
}
function getOrCreateSheet_(ss, name, headers) {
  let sh = ss.getSheetByName(name);
  if (!sh) sh = ss.insertSheet(name);
  if (sh.getLastRow() === 0) sh.appendRow(headers);
  return sh;
}
function json_(obj) {
  return ContentService.createTextOutput(JSON.stringify(obj)).setMimeType(ContentService.MimeType.JSON);
}
