#!/usr/bin/perl -w
use strict;
use warnings;

use LWP::UserAgent;

my $raw_cache = "../../tmp/leela_match_data.html";

sub maybe_load_from_cache {
  return unless -e $raw_cache;
  return unless -f $raw_cache;
  return unless -r $raw_cache;
  my $size = -s $raw_cache;
  return if $size < 1000;
  my $age = -M $raw_cache;
  return if $age > 1;

  open my $fh, "<", $raw_cache or return;
  return <$fh>;
}

my @lines = maybe_load_from_cache;

unless (@lines) {
  my $ua = LWP::UserAgent->new;
  $ua->timeout(10);
  $ua->default_header('User-Agent' => 'Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/69.0.3497.100 Safari/537.36');
  $ua->env_proxy;

  my $response = $ua->get("http://lczero.org/matches");

  unless ($response->is_success) {
    printf "HTTP/1.x 502 Bad Gateway\n\nhttp://lczero.org/matches responded: %s\n", $response->status_line;
    exit 0;
  }

  if (open my $fh, ">", "$raw_cache.tmp") {
    print $fh $response->decoded_content;
    close $fh;
    rename "$raw_cache.tmp", $raw_cache;
  };
  @lines = split "\n", $response->decoded_content;
}

unless (@lines) {
  print "HTTP/1.x 500 Internal Server Error\n";
  exit 0;
}

while (@lines) {
  $_ = shift @lines;
  /class="table-responsive/ and last;
}
/class="table-responsive/ or do {
  print "HTTP/1.x 503\n\nleela match data format may have changed (table-responsive)";
  exit 0;
};

my @fields;

while (@lines) {
  $_ = shift @lines;
  /class="table-success"/ and last;
  /<th>(.*?)<\/th>/ and push @fields, $1;
}
/class="table-success"/ or do {
  print "HTTP/1.x 503\n\nleela match data format may have changed (table-success)";
  exit 0;
};

my @rows;
my @row;
my $max_time = "";
my $max_net = "";

while (@lines) {
  $_ = shift @lines;
  if (/class="table-success/ && @row) {
    print "HTTP/1.x 503\n\nleela match data format may have changed (field-count)";
    exit 0;
  }
  s/<a href=".*?>(\d+)<\/a>/$1/;
  /<td>(.*?)<\/td>/ and push @row, $1;
  if (int @row == int @fields) {
    push @rows, [@row];
    @row = ();
  }
}

my %initial = (
  9000 => "test09",
  10000 => "test10",
  20057 => "test20",
  30002 => "test30",
  35001 => "test35",
  37001 => "test37",
  40001 => "test40",
);

sub MakeRow {
  my $row = shift;
  my %row = ();
  for (my $i = 0; $i < @fields; ++$i) {
    $row{$fields[$i]} = $row->[$i];
  }
  return %row;
}

my %nets;
my %run;


for my $row (reverse @rows) {
  my %row = MakeRow($row);

  my $candidate = $row{'Candidate'};
  if ($candidate > $max_net) {
    $max_net = $candidate;
    $max_time = $row{'Time'};
  }

  my $run = $row{'Run'};
  if ($initial{$candidate}) {
    $run{$run} = $initial{$candidate};
  }
  my $test = $run{$run};
  next unless $test;

  next unless $row{'Pass'} eq "true";
  my $elo_delta = $row{'Elo Delta'};
  my $elo_error = $row{'Elo Error Margin'};
  $elo_error =~ s/[^\d.]//g;
  $elo_error ||= 0;

  if ($nets{$test}) {
    my $prev = $nets{$test}->[-1];
    my $elo = $prev->[1];
    push @{$nets{$test}}, [$candidate, $elo + $elo_delta, ($elo_error && abs($elo_error) < 50), $elo_error];
  } else {
    push @{$nets{$test}}, [$candidate, 0, 1, $elo_error];
  }
}

my @out;

push @out, "leela_matches = {";
push @out, sprintf"  'max_net': '%s',", $max_net;
push @out, sprintf"  'max_time': '%s',", $max_time;
push @out, sprintf"  'nets': [%s],", join ", ", map "'$_'", sort keys %nets;
push @out, "  'matches': [";


while (1) {
  my @chunks;
  for my $test (sort keys %nets) {
    if (@{$nets{$test}}) {
      my $net = shift @{$nets{$test}};
      my ($id, $elo, $ok, $margin) = @$net;
      push @chunks, sprintf "'%s': [%d, %s, %d, %d]", $test, $id, ($ok ? "true" : "false"), $elo, $margin;
    }
  }

  last unless @chunks;
  push @out, sprintf "    { %s },", join ", ", @chunks;
}

push @out, "  ],";
push @out, "}";

my $out = join "\n", @out;
my $size = length $out;



#print "HTTP/1.1 200 OK\r\n";
print "Content-Type: application/json\n";
print "Content-Length: $size\r\n";
print "\r\n";
print $out;
