// Copyright 2012 Google Inc. All Rights Reserved.

/**
 * @fileoverview The script draws an animation to explain DFT by showing the
 * pattern traced out by a signal that is sampled by a spinning rod.
 * @author dwhipp@google.com (Dave Whipp)
 */

function MakeSignalRow(that, index) {
  var tr = document.createElement("tr");
  var td = document.createElement("td");
  tr.appendChild(td);
  if (index == 0) {
    td.innerHTML = "signal&nbsp;=";
  } else {
    td.innerHTML = "+";
  }

  td = document.createElement("td");
  tr.appendChild(td);
  var mag = document.createElement("input");
  td.appendChild(mag);
  mag.setAttribute("type", "number");
  mag.setAttribute("style", "width:50px;");
  mag.setAttribute("step", 0.1);
  mag.setAttribute("value", that.signal_mag[index]);
  mag.onchange = function() {
    that.signal_mag[index] = mag.valueAsNumber;
    that.changed = true;
    that.peak = 0;
    for (var i = 0; i < that.signal_mag.length; ++i) {
      that.peak += that.signal_mag[i];
    }
  }

  var td = document.createElement("td");
  tr.appendChild(td);
  td.innerHTML = "*&nbsp;sin(";

  td = document.createElement("td");
  tr.appendChild(td);
  var freq = document.createElement("input");
  td.appendChild(freq);
  freq.setAttribute("type", "number");
  freq.setAttribute("style", "width:100px;");
  freq.setAttribute("step", 0.1);
  freq.setAttribute("value", that.signal_frequencies[index]);
  freq.onchange = function() {
    that.signal_frequencies[index] = freq.valueAsNumber / that.period;
    that.changed = true;
  }

  var td = document.createElement("td");
  tr.appendChild(td);
  td.innerHTML = "*&nbsp;2&pi;t&nbsp;+";

  td = document.createElement("td");
  tr.appendChild(td);
  var phase = document.createElement("input");
  td.appendChild(phase);
  phase.setAttribute("type", "number");
  phase.setAttribute("step", 0.1);
  phase.setAttribute("style", "width:50px;");
  phase.setAttribute("value", that.signal_phase[index]);
  phase.onchange = function() {
    that.signal_phase[index] = phase.valueAsNumber;
    that.changed = true;
  }

  var td = document.createElement("td");
  tr.appendChild(td);
  td.innerHTML = "*&nbsp;&pi;)";
  return tr;
}


Signal = function(period) {
  this.signal_mag = [1, 0, 0];
  this.signal_phase = [0.0, 0.0, 0.0];
  this.signal_frequencies = [5.0, 7.0, 8.3];

  this.time = 0;
  this.period = period;

  this.width = 800;
  this.height = 200;

  this.canvas = document.createElement("canvas");
  this.canvas.setAttribute("width", this.width);
  this.canvas.setAttribute("height", this.height);

  this.points = [];

  var td1 = document.createElement("td");
  td1.setAttribute("style", "padding: 0;");
  td1.appendChild(this.canvas);
  this.changed = false;

  var td2 = document.createElement("td");
  td2.setAttribute("style", "padding: 10px;");
  var table = document.createElement("table");
  table.setAttribute("border", 0);
  td2.appendChild(table);
  var text = "signal = ";
  for (var i = 0; i < this.signal_frequencies.length; ++i) {
    table.appendChild(MakeSignalRow(this, i));
  }
  var tr = document.createElement("tr");
  table.appendChild(tr);
  this.time_label = document.createElement("td");
  td2.appendChild(this.time_label);

  this.tr = document.createElement("tr");
  this.tr.appendChild(td1);
  this.tr.appendChild(td2);

  this.peak = 0;
  for (var i = 0; i < this.signal_frequencies.length; ++i) {
    this.signal_frequencies[i] /= period;
    this.peak += this.signal_mag[i];
  }

  this.enable_rate_limit = false;
}

Signal.prototype.Update = function() {
  var dr = 0;
  for (var i = 0; i < this.signal_frequencies.length; ++i) {
    var angle = -(this.signal_frequencies[i] * this.time * 2 + this.signal_phase[i]) * Math.PI;
    dr += Math.sin(angle) * this.signal_mag[i];
  }
  this.dr = dr / this.peak;
  ++this.time;
  this.points[this.time % this.width] = (this.dr + 1) * this.height / 2;
  var text = "where t=" + (this.time / this.period).toFixed(2);
  if (this.time_label.innterText != text) {
    this.time_label.innerText = text;
  }
}

Signal.prototype.Draw = function() {
  var ctx = this.canvas.getContext("2d");
  if (this.time > 1) {
    ctx.save();
    ctx.strokeStyle = "white";
    ctx.lineWidth = 2;
    ctx.beginPath();
    if (this.time < this.width) {
      ctx.moveTo(this.time - 1, this.points[this.time - 1]);
      ctx.lineTo(this.time, this.points[this.time]);
    } else {
      this.enable_rate_limit = true;
      ctx.save();
      ctx.fillStyle = "red";
      ctx.fillRect(0, 0, this.width, this.height / 2);
      ctx.fillStyle = "blue";
      ctx.fillRect(0, this.height / 2, this.width, this.height / 2);
      ctx.restore();
      var x = this.time % this.width;
      ctx.moveTo(0, this.points[x]);
      for (var i = 1; i < this.width; ++i) {
        ctx.lineTo(i, this.points[(x + i) % this.width]);
      }
    }
    ctx.stroke();
    ctx.restore();
  } else {
    ctx.save();
    ctx.fillStyle = "red";
    ctx.fillRect(0, 0, this.width, this.height / 2);
    ctx.fillStyle = "blue";
    ctx.fillRect(0, this.height / 2, this.width, this.height / 2);
    ctx.restore();
  }
}

Signal.prototype.GetSpinnor = function(frequency, signal) {
  return new Spinnor(frequency, this);
}

Spinnor = function(frequency, signal) {
  this.signal = signal;
  this.width = 400;
  this.height = 300;

  this.spinnor_canvas = document.createElement("canvas");
  this.spinnor_canvas.setAttribute("width", this.width);
  this.spinnor_canvas.setAttribute("height", this.height);

  this.aggregate_canvas = document.createElement("canvas");
  this.aggregate_canvas.setAttribute("width", this.width);
  this.aggregate_canvas.setAttribute("height", this.height);

  this.center_x = this.width / 2;
  this.center_y = this.height / 2;
  this.radius = this.height / 2 - 10;
  this.sampling_frequency = frequency / signal.period;
  this.changed = true;

  var td1 = document.createElement("td");
  td1.setAttribute("style", "padding: 0;");
  td1.appendChild(this.spinnor_canvas);
  td1.appendChild(this.aggregate_canvas);

  var td2 = document.createElement("td");
  var label = document.createElement("label");
  label.innerHTML = "freq = ";
  this.div_summary = document.createElement("div");
  var value = document.createElement("input");
  value.setAttribute("type", "number");
  value.setAttribute("step", "0.1");
  value.setAttribute("value", frequency);

  var that = this;
  value.onchange = function() {
    that.sampling_frequency = value.valueAsNumber / signal.period;
    that.changed = true;
  }

  td2.setAttribute("style", "padding: 10px;");
  //td2.innerHTML = "freq = " + frequency.toPrecision(4);
  td2.appendChild(label);
  td2.appendChild(value);
  td2.appendChild(this.div_summary);

  this.tr = document.createElement("tr");
  this.tr.appendChild(td1);
  this.tr.appendChild(td2);

  this.total_x = 0;
  this.total_y = 0;
  this.sample_count = 0;
  this.next_sample = this.signal.time;
  if (this.sampling_frequency != 0) {
    this.next_sample += 1 / this.sampling_frequency;
  }
}

Spinnor.prototype.Update = function() {
  var angle = -this.signal.time * this.sampling_frequency * 2 * Math.PI;
  this.dx = Math.sin(angle) * this.radius;
  this.dy = Math.cos(angle) * this.radius;
  this.dr = this.signal.dr;
}

Spinnor.prototype.Draw= function() {
  var spinnor_ctx = this.spinnor_canvas.getContext("2d");
  this.ClearCanvas(spinnor_ctx);
  this.DrawSpinnor(spinnor_ctx);

  var agg_ctx = this.aggregate_canvas.getContext("2d");
  if (this.changed) {
    this.ClearCanvas(agg_ctx);
    this.total_x = 0;
    this.total_y = 0;
    this.sample_count = 0;
    this.changed = false;
  }
  this.DrawAggregate(agg_ctx);
}

Spinnor.prototype.DrawSpinnor = function(ctx) {
  var dx = this.dx;
  var dy = this.dy;
  var dr = this.dr;

  ctx.save();
  ctx.strokeStyle = "blue";
  ctx.lineWidth = 10;
  ctx.beginPath();
  ctx.moveTo(this.center_x, this.center_y);
  ctx.lineTo(this.center_x + dx, this.center_y + dy);
  ctx.closePath();
  ctx.stroke();
  ctx.restore();

  ctx.save();
  ctx.strokeStyle = "red";
  ctx.lineWidth = 10;
  ctx.beginPath();
  ctx.moveTo(this.center_x, this.center_y);
  ctx.lineTo(this.center_x - dx, this.center_y - dy);
  ctx.closePath();
  ctx.stroke();
  ctx.restore();

  ctx.save();
  ctx.strokeStyle = "black";
  ctx.lineWidth = 1;
  ctx.beginPath();
  ctx.moveTo(this.center_x - this.radius, this.center_y);
  ctx.lineTo(this.center_x + this.radius, this.center_y);
  ctx.moveTo(this.center_x, this.center_y - this.radius);
  ctx.lineTo(this.center_x, this.center_y + this.radius);
  ctx.stroke();
  ctx.restore();

  ctx.save();
  ctx.fillStyle = "white";
  ctx.strokeStyle = "white";
  ctx.lineWidth = 10;
  ctx.beginPath();
  ctx.arc(this.center_x + dx * dr, this.center_y + dy * dr, 20, 0, Math.PI*2, true);
  ctx.closePath();
  ctx.stroke();
  ctx.fill();
  ctx.restore();

  this.total_x += dx * dr;
  this.total_y += dy * dr;
  ++this.sample_count;

  if (this.signal.time >= this.next_sample) {
    var mean_x = this.total_x / this.sample_count;
    var mean_y = this.total_y / this.sample_count;
    var mean_d = Math.sqrt(mean_x*mean_x + mean_y*mean_y) * 2 * this.signal.peak / this.radius;
    var mean_a = Math.atan2(-this.total_y, this.total_x);

    this.div_summary.innerHTML = "strength = " + mean_d.toFixed(3) + "<br>angle = " + (mean_a / Math.PI).toFixed(2) + " &pi;";
    this.next_sample = this.signal.time;
    if (this.sampling_frequency != 0) {
      this.next_sample += 1 / this.sampling_frequency;
    }
  }
}

Spinnor.prototype.DrawAggregate = function(ctx) {
  var dx = this.dx;
  var dy = this.dy;
  var dr = this.dr;

  ctx.save();
  ctx.strokeStyle = "black";
  ctx.lineWidth = 1;
  ctx.moveTo(this.center_x - this.radius, this.center_y);
  ctx.lineTo(this.center_x + this.radius, this.center_y);
  ctx.moveTo(this.center_x, this.center_y - this.radius);
  ctx.lineTo(this.center_x, this.center_y + this.radius);
  ctx.stroke();
  ctx.restore();

  ctx.save();
  ctx.fillStyle = "yellow";
  ctx.strokeStyle = "lime";
  ctx.lineWidth = 1;
  ctx.beginPath();
  ctx.arc(this.center_x + dx * dr, this.center_y + dy * dr, 5, 0, Math.PI*2, true);
  ctx.closePath();
  ctx.fill();
  ctx.stroke();
  ctx.restore();
}

Animation = function(main_div, period) {
  var table = document.createElement("table");
  table.setAttribute("style", "border: 0; border-spacing: 0; padding: 0;");
  this.signal = new Signal(period);
  this.spinnors = [
      this.signal.GetSpinnor(4),
      this.signal.GetSpinnor(5),
      this.signal.GetSpinnor(6)];

  table.appendChild(this.signal.tr);

  for (var i = 0; i < this.spinnors.length; ++i) {
    table.appendChild(this.spinnors[i].tr);
  }

  main_div.appendChild(table);
}

Animation.prototype.Update = function() {
  this.signal.Update();
  for (var i = 0; i < this.spinnors.length; ++i) {
    if (this.signal.changed) {
      this.spinnors[i].changed = true;
    }
    this.spinnors[i].Update();
  }
  this.signal.changed = false;
}

Spinnor.prototype.ClearCanvas = function(ctx) {
  ctx.save();
  ctx.fillStyle = "lime";
  ctx.fillRect(0, 0, this.width, this.height);
  ctx.restore();
}

Animation.prototype.Draw= function() {
  this.Update();
  if (this.slow == 0) {
    this.signal.Draw();
  }
  for (var i = 0; i < this.spinnors.length; ++i) {
    this.spinnors[i].Draw();
  }
}


function DrawFourier(main_div_name) {
  var main_div = document.getElementById(main_div_name);

  var animation_div = document.createElement("div");
  var animation = new Animation(animation_div, 800);
  animation.slow = 0;

  var animation_ms = 10;
  var count = 0;
  var cpu_monitor = function() {
    if (animation.signal.enable_rate_limit) {
      if (count < 100) {
        ++animation.slow;
      } else if (animation.slow > 0) {
        --animation.slow;
      }
      count = 0;
    }
  };

  var animate = function() {
    ++count;
    animation.Draw();
  };
  main_div.innerHTML = "";
  main_div.appendChild(animation_div);

  setInterval(animate, animation_ms);
  setInterval(cpu_monitor, animation_ms * 110);
}
