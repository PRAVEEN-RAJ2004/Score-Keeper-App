package com.example.scorekeeperapp;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class MainActivity extends AppCompatActivity {

    // ── Score state ──────────────────────────────────────────────────────────
    private int teamAScore = 0;
    private int teamBScore = 0;
    private String currentSport = "Basketball";

    // ── View references ───────────────────────────────────────────────────────
    private TextView tvTeamAScore, tvTeamBScore;
    private TextView tvTeamAName,  tvTeamBName;
    private TextView tvWinnerBadge;

    // Team A buttons
    private MaterialButton btnA1, btnA2, btnA3, btnA4;
    private MaterialButton btnAMinus;

    // Team B buttons
    private MaterialButton btnB1, btnB2, btnB3, btnB4;
    private MaterialButton btnBMinus;

    // Sport options
    private static final String[] SPORTS = {"Basketball", "American Football", "Soccer", "Volleyball"};

    // ── Lifecycle ─────────────────────────────────────────────────────────────
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bindViews();
        setupSportSpinner();
        setupTeamNameEditing();
        setupScoringButtons();
        setupResetButton();

        updateButtonLabels();
        updateScoreDisplay();
    }

    // ── View binding ─────────────────────────────────────────────────────────
    private void bindViews() {
        tvTeamAScore  = findViewById(R.id.tv_team_a_score);
        tvTeamBScore  = findViewById(R.id.tv_team_b_score);
        tvTeamAName   = findViewById(R.id.tv_team_a_name);
        tvTeamBName   = findViewById(R.id.tv_team_b_name);
        tvWinnerBadge = findViewById(R.id.tv_winner_badge);

        btnA1    = findViewById(R.id.btn_a1);
        btnA2    = findViewById(R.id.btn_a2);
        btnA3    = findViewById(R.id.btn_a3);
        btnA4    = findViewById(R.id.btn_a4);
        btnAMinus = findViewById(R.id.btn_a_minus);

        btnB1    = findViewById(R.id.btn_b1);
        btnB2    = findViewById(R.id.btn_b2);
        btnB3    = findViewById(R.id.btn_b3);
        btnB4    = findViewById(R.id.btn_b4);
        btnBMinus = findViewById(R.id.btn_b_minus);
    }

    // ── Sport spinner ─────────────────────────────────────────────────────────
    private void setupSportSpinner() {
        Spinner spinner = findViewById(R.id.spinner_sport);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, SPORTS);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);

        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                currentSport = SPORTS[pos];
                updateButtonLabels();
                hardReset();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    // ── Team name editing ─────────────────────────────────────────────────────
    private void setupTeamNameEditing() {
        tvTeamAName.setOnClickListener(v -> showEditNameDialog(true));
        tvTeamBName.setOnClickListener(v -> showEditNameDialog(false));
    }

    private void showEditNameDialog(boolean isTeamA) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.DialogTheme);
        builder.setTitle(isTeamA ? "Rename Team A" : "Rename Team B");

        final EditText input = new EditText(this);
        input.setText(isTeamA ? tvTeamAName.getText() : tvTeamBName.getText());
        input.setSelectAllOnFocus(true);
        input.setPadding(48, 24, 48, 24);
        builder.setView(input);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String name = input.getText().toString().trim();
            if (!name.isEmpty()) {
                if (isTeamA) tvTeamAName.setText(name);
                else         tvTeamBName.setText(name);
                updateWinnerBadge();
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    // ── Scoring buttons ───────────────────────────────────────────────────────
    private void setupScoringButtons() {
        // Team A
        btnA1.setOnClickListener(v -> addScore(true, 1));
        btnA2.setOnClickListener(v -> addScore(true, getBtn2Points()));
        btnA3.setOnClickListener(v -> addScore(true, getBtn3Points()));
        btnA4.setOnClickListener(v -> addScore(true, getBtn4Points()));
        btnAMinus.setOnClickListener(v -> subtractScore(true));

        // Team B
        btnB1.setOnClickListener(v -> addScore(false, 1));
        btnB2.setOnClickListener(v -> addScore(false, getBtn2Points()));
        btnB3.setOnClickListener(v -> addScore(false, getBtn3Points()));
        btnB4.setOnClickListener(v -> addScore(false, getBtn4Points()));
        btnBMinus.setOnClickListener(v -> subtractScore(false));
    }

    private void addScore(boolean isTeamA, int points) {
        if (isTeamA) teamAScore += points;
        else         teamBScore += points;
        updateScoreDisplay();
    }

    private void subtractScore(boolean isTeamA) {
        if (isTeamA) {
            if (teamAScore > 0) { teamAScore--; updateScoreDisplay(); }
            else showNegativeToast();
        } else {
            if (teamBScore > 0) { teamBScore--; updateScoreDisplay(); }
            else showNegativeToast();
        }
    }

    private void showNegativeToast() {
        Toast.makeText(this, "Score cannot go below 0", Toast.LENGTH_SHORT).show();
    }

    // ── Point values per sport ────────────────────────────────────────────────
    private int getBtn2Points() {
        switch (currentSport) {
            case "American Football": return 2;   // 2-pt conversion
            case "Volleyball":        return 1;   // same as btn1
            default:                  return 2;   // basketball 2-ptr
        }
    }

    private int getBtn3Points() {
        switch (currentSport) {
            case "American Football": return 3;   // Field Goal
            case "Volleyball":        return 1;
            default:                  return 3;   // basketball 3-ptr
        }
    }

    private int getBtn4Points() {
        switch (currentSport) {
            case "American Football": return 6;   // Touchdown
            case "Soccer":            return 1;
            case "Volleyball":        return 1;
            default:                  return 1;
        }
    }

    // ── Button label refresh ──────────────────────────────────────────────────
    private void updateButtonLabels() {
        String[] labels;
        switch (currentSport) {
            case "American Football":
                labels = new String[]{
                        "Extra Point\n+1",
                        "2-Pt Conv.\n+2",
                        "Field Goal\n+3",
                        "Touchdown\n+6"
                };
                setAllButtonLabels(labels);
                btnA4.setVisibility(View.VISIBLE);
                btnB4.setVisibility(View.VISIBLE);
                break;

            case "Soccer":
                labels = new String[]{
                        "⚽ Goal\n+1",
                        "Penalty\n+1",
                        "Free Kick\n+1",
                        "Header\n+1"
                };
                setAllButtonLabels(labels);
                btnA4.setVisibility(View.VISIBLE);
                btnB4.setVisibility(View.VISIBLE);
                break;

            case "Volleyball":
                labels = new String[]{
                        "Spike\n+1",
                        "Ace\n+1",
                        "Block\n+1",
                        "Rally\n+1"
                };
                setAllButtonLabels(labels);
                btnA4.setVisibility(View.VISIBLE);
                btnB4.setVisibility(View.VISIBLE);
                break;

            default: // Basketball
                labels = new String[]{
                        "Free Throw\n+1",
                        "2 Pointer\n+2",
                        "3 Pointer\n+3",
                        ""
                };
                setAllButtonLabels(labels);
                btnA4.setVisibility(View.GONE);
                btnB4.setVisibility(View.GONE);
                break;
        }
    }

    private void setAllButtonLabels(String[] labels) {
        btnA1.setText(labels[0]); btnB1.setText(labels[0]);
        btnA2.setText(labels[1]); btnB2.setText(labels[1]);
        btnA3.setText(labels[2]); btnB3.setText(labels[2]);
        if (labels.length > 3) {
            btnA4.setText(labels[3]);
            btnB4.setText(labels[3]);
        }
    }

    // ── Score display & winner badge ──────────────────────────────────────────
    private void updateScoreDisplay() {
        tvTeamAScore.setText(String.valueOf(teamAScore));
        tvTeamBScore.setText(String.valueOf(teamBScore));
        updateWinnerBadge();
    }

    private void updateWinnerBadge() {
        String teamA = tvTeamAName.getText().toString();
        String teamB = tvTeamBName.getText().toString();

        if (teamAScore == 0 && teamBScore == 0) {
            tvWinnerBadge.setVisibility(View.GONE);
        } else if (teamAScore > teamBScore) {
            tvWinnerBadge.setVisibility(View.VISIBLE);
            tvWinnerBadge.setText("🏆 " + teamA + " leading");
        } else if (teamBScore > teamAScore) {
            tvWinnerBadge.setVisibility(View.VISIBLE);
            tvWinnerBadge.setText("🏆 " + teamB + " leading");
        } else {
            tvWinnerBadge.setVisibility(View.VISIBLE);
            tvWinnerBadge.setText("⚡ It's a tie!");
        }
    }

    // ── Reset ─────────────────────────────────────────────────────────────────
    private void setupResetButton() {
        Button btnReset = findViewById(R.id.btn_reset);
        btnReset.setOnClickListener(v -> confirmReset());
    }

    private void confirmReset() {
        new AlertDialog.Builder(this, R.style.DialogTheme)
                .setTitle("Reset Scores?")
                .setMessage("This will clear both scores to 0.")
                .setPositiveButton("Reset", (d, w) -> hardReset())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void hardReset() {
        teamAScore = 0;
        teamBScore = 0;
        updateScoreDisplay();
    }
}
